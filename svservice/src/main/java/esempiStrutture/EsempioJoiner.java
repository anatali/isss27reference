package esempiStrutture;

import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import svdomain.Q;
import svdomain.R2;
import svdomain.R2.Coppia;
import svservice.Codifica;
import unibo.basicomm23.utils.CommUtils;

public class EsempioJoiner {

	public void doJob(Q q1, Q q2) {
		//R2.Coppia v = new R2.Coppia(Q.of(1), Q.of(2));		
		//List<Q> qs = (List.of(v.x(), v.y()));
		
		CommUtils.outblue("EsempioJoiner | q1=" + q1 + " q2=" + q2);
		List<Q> qs = List.of(q1, q2);
		//-----------------------------------------------------------------				
		String ss = qs.stream().map(Codifica::termine).collect(Collectors.joining(",", "[", "]"));  		
		CommUtils.outcyan("EsempioJoiner | ss= " + ss);
		
		
		//-----------------------------------------------------------------
		StringJoiner joiner = new StringJoiner(",", "[", "]");
		for (Q q : qs) {
		    joiner.add(Codifica.termine(q));
		}
		String ss1 = joiner.toString();		
		CommUtils.outcyan("EsempioJoiner | ss1=" + ss1);
		
		
		//-----------------------------------------------------------------
        Optional<Q> sum = qs.stream().collect(Collectors.reducing((a, b) -> a.piu(b) ));
        sum.ifPresent(System.out::println);  // Output: 

	}
	
	public static void main(String[] args) {
//		String[] ss = {"uno", "due", "tre"};
//		String s = String.join(",", ss);
//		System.out.println(s);
		new EsempioJoiner().doJob( Q.of(1, 2), Q.of(3, 1) );
	}
}
