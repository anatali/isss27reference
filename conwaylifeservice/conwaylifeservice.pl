%====================================================================================
% conwaylifeservice description   
%====================================================================================
system(conwaylifeservice).   %%[Claude, Nov 2026] CONTEXT INFO
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
%====================================================================================
context(ctxconwaylife, "localhost",  "TCP", "8945").
 qactor( conwaylifeappl, ctxconwaylife, "it.unibo.conwaylifeappl.Conwaylifeappl").
 static(conwaylifeappl).
