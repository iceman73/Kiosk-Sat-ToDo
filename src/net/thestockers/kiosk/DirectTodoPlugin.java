package net.thestockers.kiosk;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.PluginHost;
import java.util.*;
public final class DirectTodoPlugin implements KioskPlugin {
    private static final String PREFIX = "ks.ha.subscription.";
    private static final String[] KEYS = {"costco", "supermarket", "reminders"};
    private static final String[] ENTITIES = {"todo.bjs_costco", "todo.supermarket", "todo.reminders"};
    private PluginHost host;
    private final Map<String, Map<String,Object>> last = new HashMap<>();
    private final Map<String,Integer> revisions = new HashMap<>();
    private int generation;
    private static Map<String,Object> map(Object... pairs) {
        Map<String,Object> result = new LinkedHashMap<>();
        for (int i=0; i<pairs.length; i+=2) result.put((String)pairs[i], pairs[i+1]);
        return result;
    }
    private static String entity(String key) {
        for(int i=0;i<KEYS.length;i++) if(KEYS[i].equals(key)) return ENTITIES[i];
        return null;
    }
    private void publish(String key, Map<String,Object> data) {
        if(host==null || data.equals(last.get(key))) return;
        host.publishCardData(key,data);
        last.put(key,data);
    }
    private void status(String key,String message) {
        publish(key,map("ready",false,"message",message,"pending_count",0,"completed_count",0,
                "pending",Collections.emptyList(),"completed",Collections.emptyList()));
    }
    @Override public void start(PluginHost host, Map<String,Object> settings) {
        this.host=host; generation++; last.clear(); revisions.clear();
        for(String key:KEYS) {
            revisions.put(key,0);
            status(key,"Connecting to Home Assistant…");
            subscribe(key);
        }
    }
    private void subscribe(String key) {
        final int session=generation;
        host.haSubscribe(key,map("type","todo/item/subscribe","entity_id",entity(key)),(ok,data,error)->{
            if(host==null || session!=generation) return;
            if(!ok) status(key,"Subscription failed. Re-enable plugin to retry.");
        });
    }
    private void accept(String key,Object result) {
        if(!(result instanceof Map) || !(((Map<?,?>)result).get("items") instanceof List)) {
            status(key,"Invalid list response."); return;
        }
        List<Map<String,Object>> pending=new ArrayList<>(), completed=new ArrayList<>();
        int pc=0, cc=0;
        for(Object obj:(List<?>)((Map<?,?>)result).get("items")) {
            if(!(obj instanceof Map)) continue;
            Map<?,?> raw=(Map<?,?>)obj;
            Object uid=raw.get("uid"), summary=raw.get("summary"), state=raw.get("status");
            if(!(uid instanceof String) || ((String)uid).isEmpty() || ((String)uid).length()>256 || !(summary instanceof String)) continue;
            if(!"needs_action".equals(state) && !"completed".equals(state)) continue;
            String title=(String)summary;
            if(title.length()>160) title=title.substring(0,159)+"…";
            Map<String,Object> item=map("uid",uid,"summary",title);
            if("completed".equals(state)) {cc++; if(completed.size()<10) completed.add(item);}
            else {pc++; if(pending.size()<16) pending.add(item);}
        }
        publish(key,map("ready",true,"message","Live","pending_count",pc,"completed_count",cc,"pending",pending,"completed",completed));
    }
    private void refresh(String key) {
        final int session=generation, revision=revisions.get(key);
        host.haCall(map("type","todo/item/list","entity_id",entity(key)),(ok,data,error)->{
            if(host==null || session!=generation || revision!=revisions.get(key)) return;
            if(ok) accept(key,data); else status(key,"List refresh failed.");
        });
    }
    @Override public void onEvent(String event, Map<String,Object> payload) {
        if(host==null || !event.startsWith(PREFIX)) return;
        String key=event.substring(PREFIX.length());
        if(entity(key)==null) return;
        revisions.put(key,revisions.get(key)+1);
        String type=String.valueOf(payload.get("type"));
        switch(type) {
            case "event": accept(key,payload.get("event")); break;
            case "disconnected": status(key,"Disconnected — waiting for Home Assistant."); break;
            case "resubscribed": status(key,"Reconnecting…"); refresh(key); break;
            case "overflow": status(key,"Refreshing list…"); refresh(key); break;
            case "too_large": status(key,"List too large. Open Home Assistant to manage it."); break;
            case "ended": status(key,"Subscription ended. Re-enable plugin to retry."); break;
            default: break;
        }
    }
    @Override public void configure(Map<String,Object> settings) {}
    @Override public void execute(String command,Map<String,Object> arguments) {}
    @Override public void stop() {generation++; host=null; last.clear(); revisions.clear();}
}
