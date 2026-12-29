%====================================================================================
% es00system description   
%====================================================================================
system(es00system).   %%[Claude, Nov 2026] CONTEXT INFO
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
%====================================================================================
context(ctxes00, "localhost",  "TCP", "8010").
 qactor( hello, ctxes00, "it.unibo.hello.Hello").
 static(hello).
