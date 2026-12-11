package io.github.iceman73.kiosk;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.PluginHost;
import java.util.*;
public final class DirectTodoPlugin implements KioskPlugin {
 private static final String PREFIX="ks.ha.subscription.";
 private static final int LIMIT=7;
 private PluginHost host;
 private int generation, serial;
 private final Map<String,String> subscriptions=new LinkedHashMap<>();
 private final Map<String,Map<String,Object>> lists=new LinkedHashMap<>();
 private final Map<String,Integer> revisions=new HashMap<>();
 private final Set<String> failed=new HashSet<>();
 private boolean busy;
 private static Map<String,Object> map(Object... p){Map<String,Object> r=new LinkedHashMap<>();for(int i=0;i<p.length;i+=2)r.put((String)p[i],p[i+1]);return r;}
 private void publish(){if(host!=null)host.publishCardData("lists",new LinkedHashMap<>(lists));}
 private void status(String id,String msg){lists.put(id,map("ready",false,"message",msg,"pending_count",0,"completed_count",0,"pending",Collections.emptyList(),"completed",Collections.emptyList()));}
 @Override public void start(PluginHost h,Map<String,Object> settings){
   host=h;generation++;serial=0;busy=false;subscriptions.clear();lists.clear();revisions.clear();failed.clear();
   final int g=generation;
   host.haSubscribe("discovery",map("type","render_template","template","lists:{{ states.todo | map(attribute='entity_id') | sort | join(',') }}"),(ok,data,error)->{if(host!=null&&g==generation&&!ok)host.log("To-do discovery failed");});
 }
 private void discover(Object event){
   if(!(event instanceof Map))return;
   Object result=((Map<?,?>)event).get("result");
   if(!(result instanceof String)||!((String)result).startsWith("lists:"))return;
   Set<String> wanted=new LinkedHashSet<>();for(String id:((String)result).substring(6).split(",")){
     if(id.matches("todo\\.[a-z0-9_]+")&&id.length()<=255&&wanted.size()<LIMIT)wanted.add(id);
   }
   for(String id:new ArrayList<>(subscriptions.keySet()))if(!wanted.contains(id)){host.haUnsubscribe(subscriptions.remove(id));revisions.remove(id);failed.remove(id);}
   lists.keySet().retainAll(wanted);failed.retainAll(wanted);
   for(String id:wanted)if(!lists.containsKey(id))status(id,"Connecting to Home Assistant…");
   publish();next();
 }
 private void next(){
   if(host==null||busy)return;
   for(String id:lists.keySet())if(!subscriptions.containsKey(id)&&!failed.contains(id)){
     String key="list"+(++serial);subscriptions.put(id,key);revisions.put(id,0);busy=true;final int g=generation;
     host.haSubscribe(key,map("type","todo/item/subscribe","entity_id",id),(ok,data,error)->{
       if(host==null||g!=generation)return;
       busy=false;
       if(!ok&&key.equals(subscriptions.get(id))){subscriptions.remove(id);failed.add(id);status(id,"Subscription failed — re-enable plugin to retry.");publish();}
       next();
     });return;
   }
 }
 private void accept(String id,Object result){
   if(!(result instanceof Map)||!(((Map<?,?>)result).get("items") instanceof List)){status(id,"Invalid list response.");publish();return;}
   List<Map<String,Object>> p=new ArrayList<>(),c=new ArrayList<>();int pc=0,cc=0;
   for(Object o:(List<?>)((Map<?,?>)result).get("items")){
     if(!(o instanceof Map))continue;Map<?,?> r=(Map<?,?>)o;Object uid=r.get("uid"),summary=r.get("summary"),state=r.get("status");
     if(!(uid instanceof String)||((String)uid).isEmpty()||((String)uid).length()>256||!(summary instanceof String))continue;
     if(!"completed".equals(state)&&!"needs_action".equals(state))continue;
     String title=(String)summary;if(title.length()>80)title=title.substring(0,79)+"…";
     Object rawDue=r.get("due");
     String due=rawDue instanceof String?(String)rawDue:"";
     if(due.length()>40||!due.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}([T ][0-9:.+Z-]+)?"))due="";
     Map<String,Object> item=map("uid",uid,"summary",title,"due",due);
     if("completed".equals(state)){cc++;if(c.size()<5)c.add(item);}else{pc++;if(p.size()<10)p.add(item);}
   }
   lists.put(id,map("ready",true,"message","Live","pending_count",pc,"completed_count",cc,"pending",p,"completed",c));publish();
 }
 private void refresh(String id,String key){
   final int g=generation,rev=revisions.get(id);
   host.haCall(map("type","todo/item/list","entity_id",id),(ok,data,error)->{
     if(host==null||g!=generation||!key.equals(subscriptions.get(id))||!Objects.equals(rev,revisions.get(id)))return;
     if(ok)accept(id,data);else{status(id,"List refresh failed.");publish();}
   });
 }
 @Override public void onEvent(String event,Map<String,Object> payload){
   if(host==null||!event.startsWith(PREFIX))return;
   String key=event.substring(PREFIX.length()),type=String.valueOf(payload.get("type"));
   if("discovery".equals(key)){if("event".equals(type))discover(payload.get("event"));return;}
   String id=null;for(Map.Entry<String,String> e:subscriptions.entrySet())if(key.equals(e.getValue())){id=e.getKey();break;}if(id==null)return;
   revisions.put(id,revisions.get(id)+1);
   switch(type){
    case "event":accept(id,payload.get("event"));break;
    case "disconnected":status(id,"Disconnected");publish();break;
    case "resubscribed":case "overflow":status(id,"Refreshing list…");publish();refresh(id,key);break;
    case "too_large":status(id,"List too large");publish();break;
    case "ended":subscriptions.remove(id);failed.add(id);status(id,"Subscription ended — re-enable plugin to retry.");publish();break;
    default:break;
   }
 }
 @Override public void configure(Map<String,Object> settings){}
 @Override public void execute(String command,Map<String,Object> arguments){}
 @Override public void stop(){generation++;host=null;busy=false;subscriptions.clear();lists.clear();revisions.clear();failed.clear();}
}
