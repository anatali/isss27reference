package conwaylifeservice;
import java.util.Observable;

import unibo.basicomm23.interfaces.IApplMessage;
import unibo.basicomm23.interfaces.IObserver;
import unibo.basicomm23.interfaces.Interaction;
import unibo.basicomm23.msg.ProtocolType;
import unibo.basicomm23.utils.CommUtils;
import unibo.basicomm23.utils.CommUtilsOrig;
import unibo.basicomm23.utils.ConnectionFactory;
import unibo.basicomm23.ws.WsConnection;

public class WsConnCaller implements IObserver{
	private Interaction conn ;
	private String name = "demo";
	//private IApplMessage evalRequest = CommUtils.buildRequest(name, "join",  "join(demo)", "conwaylifeappl");
	private IApplMessage join      = CommUtils.buildDispatch(name, "join",   "join(demo)", "conwaylifeappl");
	private IApplMessage start     = CommUtils.buildDispatch("demo", "start",  "start(demo)",    "conwaylifeappl");
	private IApplMessage setcell12 = CommUtils.buildDispatch("demo", "cell",   "cell(demo,1,2)", "conwaylifeappl");
	private IApplMessage setcell22 = CommUtils.buildDispatch("demo", "cell",   "cell(demo,2,2)", "conwaylifeappl");
	private IApplMessage setcell32 = CommUtils.buildDispatch("demo", "cell",   "cell(demo,3,2)", "conwaylifeappl");
	private IApplMessage stop      = CommUtils.buildDispatch("demo", "stop",   "stop(demo)",     "conwaylifeappl");
	
	public WsConnCaller() {
		doJob();
	}
	
	protected void doJob() {
		//conn = ConnectionFactory.createClientSupport(ProtocolType.tcp, "localhost", "8945");
		
		conn = ConnectionFactory.createClientSupport(ProtocolType.ws, "localhost:8945", "conwaylifeappl");
		if( conn == null ) {
			CommUtils.outred(name + " | conn is null");
			return;
		}
		((WsConnection) conn).addObserver(this);
		CommUtils.outblue(name + " | sending=" + join);
		try {
			conn.forward(join);
			Thread.sleep(1000);
			CommUtils.outblue(name + " | sending setcells"  );
			conn.forward(setcell12);
			conn.forward(setcell22);
			conn.forward(setcell32);
			CommUtils.outmagenta(name + " | sending=" + start);
			conn.forward(start);
			Thread.sleep(6000);
			CommUtils.outmagenta(name + " | sending=" + stop);
			conn.forward(stop);
		} catch (Exception e) {
 			e.printStackTrace();
		}
	}

	@Override 
	public void update(Observable o, Object arg) {
		//CommUtils.outyellow("WSConnectionUsage | riceve da observale: " + o + " la info:" + arg);		
		update(arg.toString() );
	}


	@Override
	public void update(String message) {
		CommUtilsOrig.outcyan(name + " | update elabora: " + message);
	} 

	public static void main(String[] args) {
		new WsConnCaller();
	}

}