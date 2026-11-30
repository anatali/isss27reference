%====================================================================================
% mapservice description   
%====================================================================================
system(mapservice).   %%[Claude, Nov 2026] CONTEXT INFO
request( evallogistic, args(R,X0,N) ).
reply( logisticdone, done(TODO) ).  %%for evallogistic
reply( logisticfailed, failed(CAUSE) ).  %%for evallogistic
%%--- CONTEXT INFO: msgdoc/2 replyfor/2 internalmsg/1
replyfor( logisticdone, evallogistic ).
replyfor( logisticfailed, evallogistic ).
%====================================================================================
context(ctxmapservice, "localhost",  "TCP", "8333").
 qactor( mapservice, ctxmapservice, "it.unibo.mapservice.Mapservice").
 static(mapservice).
  qactor( viewer, ctxmapservice, "it.unibo.viewer.Viewer").
 static(viewer).
hidden(viewer).
