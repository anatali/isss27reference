import argparse
import datetime
import json
import re
import subprocess
import sys
from pathlib import Path


def fetch_issues(repo: str, label: str) -> list[dict]:
    cmd = [
        "gh",
        "issue",
        "list",
        "--label",
        label,
        "--state",
        "all",
        "--limit",
        "500",
        "--json",
        "number,title,state,body,comments,url,createdAt",
    ]
    if repo:
        cmd.extend(["--repo", repo])

    try:
        result = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            encoding="utf-8",
            errors="replace",
            check=True,
        )
    except FileNotFoundError:
        print("Errore: comando 'gh' non trovato. Installa GitHub CLI e aggiungila al PATH.", file=sys.stderr)
        sys.exit(1)
    except subprocess.CalledProcessError as exc:
        print(f"Errore nell'esecuzione di 'gh': {exc.stderr.strip()}", file=sys.stderr)
        sys.exit(1)

    if not result.stdout.strip():
        return []

    return json.loads(result.stdout)


def matches_project(issue: dict, project: str) -> bool:
    if not project:
        return True

    title = issue.get("title") or ""
    body = issue.get("body") or ""
    escaped = re.escape(project)

    title_pattern = rf"\[\s*{escaped}\s*\]"
    body_pattern = rf"(?im)^(#+\s*Progetto\s*\r?\n\s*|[-*]?\s*Progetto:\s*){escaped}\b"

    return bool(re.search(title_pattern, title) or re.search(body_pattern, body))


def extract_d_order(title: str) -> int:
    match = re.search(r"\bD(\d+)\b", title or "")
    if match:
        return int(match.group(1))
    return sys.maxsize


def format_date(iso_str: str | None) -> str:
    if not iso_str:
        return ""
    try:
        cleaned = iso_str.replace("Z", "+00:00")
        return datetime.datetime.fromisoformat(cleaned).strftime("%Y-%m-%d")
    except ValueError:
        return iso_str[:10]


def build_markdown(issues: list[dict], project: str, label: str) -> str:
    enriched = []
    for issue in issues:
        title = issue.get("title") or ""
        enriched.append(
            {
                "d_order": extract_d_order(title),
                "number": issue.get("number"),
                "title": title,
                "state": issue.get("state") or "",
                "body": (issue.get("body") or "").strip(),
                "comments": issue.get("comments") or [],
                "url": issue.get("url") or "",
            }
        )

    enriched.sort(key=lambda item: (item["d_order"], item["number"] or 0))

    now_str = datetime.datetime.now().strftime("%Y-%m-%d %H:%M")
    doc_title = f"Analisi dei Requisiti — {project}" if project else "Analisi dei Requisiti"

    lines: list[str] = [
        f"# {doc_title}",
        "",
        f"> Generato automaticamente il {now_str} dalle issue con label `{label}`.",
        "",
        "## Indice delle decisioni / domande",
        "",
        "| Ordine | Titolo | Stato | Issue |",
        "| :--- | :--- | :--- | :--- |",
    ]

    for item in enriched:
        d_tag = f"D{item['d_order']}" if item["d_order"] != sys.maxsize else "-"
        lines.append(
            f"| {d_tag} | {item['title']} | {item['state']} | [#{item['number']}]({item['url']}) |"
        )

    lines.extend(["", "---", "", "## Dettaglio domande e risposte", ""])

    for item in enriched:
        lines.extend(
            [
                f"### {item['title']} (#{item['number']})",
                f"- **Stato:** {item['state']}",
                f"- **Link:** {item['url']}",
                "",
                "#### Testo della domanda",
                item["body"] if item["body"] else "_Nessun testo presente._",
                "",
                "#### Risposte / Commenti",
            ]
        )

        comments = item["comments"]
        if comments:
            for c in comments:
                author = ((c.get("author") or {}).get("login")) or "utente"
                date_str = format_date(c.get("createdAt"))
                header = f"> **{author}** ({date_str}):" if date_str else f"> **{author}**:"
                lines.append(header)
                for c_line in (c.get("body") or "").splitlines():
                    lines.append(f"> {c_line}")
                lines.append("")
        else:
            lines.extend(["_Nessun commento presente._", ""])

        lines.extend(
            [
                "#### Decisione / Assunzione consolidata",
                "<!-- Inserisci o fai sintetizzare qui la decisione finale per docs/requisiti.md -->",
                "",
                "---",
                "",
            ]
        )

    return "\n".join(lines).rstrip() + "\n"


def main() -> None:
    print("STARTING ...")
    parser = argparse.ArgumentParser(
        description="Estrae e ordina le issue 'domanda-committente' per generare una bozza di requisiti."
    )
    parser.add_argument("--repo", default="", help="Repository nel formato 'owner/repo' (opzionale)")
    parser.add_argument("--progetto", default="", help="Filtra per nome progetto (opzionale)")
    ##parser.add_argument("--label", default="domanda-committente", help="Label delle issue da estrarre")
    parser.add_argument("--label", default="progetto-mapservice", help="Label delle issue da estrarre")
    parser.add_argument("--out", default="bozza-requisiti.md", help="Percorso del file Markdown di output")
    args = parser.parse_args()

    print("Recupero delle issue da GitHub...")
    issues = fetch_issues(args.repo, args.label)
    filtered = [issue for issue in issues if matches_project(issue, args.progetto)]

    markdown = build_markdown(filtered, args.progetto, args.label)
    out_path = Path(args.out)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(markdown, encoding="utf-8")

    print(f"File generato con successo: {out_path} ({len(filtered)} issue elaborate)")


if __name__ == "__main__":
    main()
    
# python estrai_domande.py --progetto contentLab --out contentLab/docs/bozza-requisiti.md