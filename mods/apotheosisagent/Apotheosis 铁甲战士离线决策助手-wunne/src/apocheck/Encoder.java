package apocheck;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import com.google.gson.*;
final class Encoder {
 final CombatNet net;
 final Outlook outlook=new Outlook();
 final JsonObject f,t;final JsonArray policy;
 int branch(Tok g){return g.val("turn")>0?0:policy.get(g.val("decision_kind")).getAsInt();}
 final TreeMap<Integer,JsonObject> seg=new TreeMap<>();
 final Map<String,Integer> ids=new HashMap<>();
 Encoder(ZipFile z)throws Exception{this(z,"pi3c10");}
 Encoder(ZipFile z,String model)throws Exception{
  JsonObject o=new JsonParser().parse(new InputStreamReader(z.getInputStream(z.getEntry("ApotheosisAgent/models/"+model+"/agent.json")),"UTF-8")).getAsJsonObject();policy=o.getAsJsonObject("model").getAsJsonArray("policy_kind_group");f=o.getAsJsonObject("featurizer");t=o.getAsJsonObject("tables");
  int p=1;for(JsonElement e:t.getAsJsonArray("segments")){JsonObject s=e.getAsJsonObject();seg.put(p,s);p+=s.has("rows")?s.get("rows").getAsInt():s.has("hi")?s.get("hi").getAsInt()-s.get("lo").getAsInt():1;}
  if(p!=t.get("rows").getAsInt())throw new IOException("segments "+p);
  try(BufferedReader br=new BufferedReader(new InputStreamReader(z.getInputStream(z.getEntry("ApotheosisAgent/crates/sts-generated/src/ids.lock")),"UTF-8"))){String l;while((l=br.readLine())!=null){String[] a=l.split("\t");if(a.length>=4&&a[0].equals("id"))ids.put(a[1]+":"+a[3],1+Integer.parseInt(a[2]));}}
  net=new CombatNet(z,model);
 }
 int id(String group,String key){return ids.getOrDefault(group+":"+key,0);}
 int code(String group,String key){JsonObject e=f.getAsJsonObject("enum").getAsJsonObject(group);return e!=null&&e.has(key)?e.get(key).getAsInt():0;}
 void row(float[] x,int r){
  Map.Entry<Integer,JsonObject> entry=seg.floorEntry(r);int i=r-entry.getKey();JsonObject s=entry.getValue();float[] w=net.get(s.get("param").getAsString());
  if(!s.get("kind").getAsString().equals("num")){for(int d=0;d<256;d++)x[d]+=w[i*256+d];return;}
  String c=s.get("cls").getAsString();float[] phi=net.get("encoder.tables.ple_"+c);int n=phi.length/(s.get("hi").getAsInt()-s.get("lo").getAsInt());
  if(c.equals("Q")){float[] z=net.get("encoder.tables.code.Q"),v=new float[z.length/n];for(int j=0;j<n;j++)for(int k=0;k<v.length;k++)v[k]+=phi[i*n+j]*z[j*v.length+k];for(int d=0;d<256;d++)x[d]+=CombatNet.dot(w,d*v.length,v,0,v.length);}
  else for(int j=0;j<n;j++){float a=phi[i*n+j];if(a!=0)for(int d=0;d<256;d++)x[d]+=a*w[j*256+d];}
 }
 static class Tok extends HashMap<String,Integer>{String type,table,label;int src,cr;int[] bags;Tok(String t,String col){type=t;table=col;}Tok v(String k,int n){put(k,n);return this;}int val(String k){return getOrDefault(k,0);}}
 float[] embed(Tok a){String type=a.type;JsonObject g=f.getAsJsonObject("groups").getAsJsonObject(type);int[] values=new int[g.getAsJsonArray("lo").size()];int j=0;
  if(a.table!=null){JsonObject col=a.table.equals("card")?f.getAsJsonObject("card_col"):f.getAsJsonObject("col").getAsJsonObject(a.table);int[] fields=new int[512];if(type.equals("ACTION")&&a.val("verb")!=1&&a.val("verb")!=4)Arrays.fill(fields,-100000);else for(Map.Entry<String,JsonElement> e:col.entrySet())fields[e.getValue().getAsInt()]=a.val(e.getKey());for(JsonElement v:g.getAsJsonArray("cols"))values[j++]=fields[v.getAsInt()];}
  for(JsonElement v:g.getAsJsonArray("derived")){JsonArray ar=v.getAsJsonArray();int n=ar.get(1).getAsInt();String key=ar.get(0).getAsString();for(int i=0;i<n;i++)values[j++]=a.getOrDefault(key+(n==1?"":i),-100000);}
  float[] x=new float[256];for(int i=0;i<values.length;i++){int lo=g.getAsJsonArray("lo").get(i).getAsInt(),hi=g.getAsJsonArray("hi").get(i).getAsInt();if(values[i]>lo)row(x,Math.min(hi,values[i])+g.getAsJsonArray("off").get(i).getAsInt());}
  row(x,f.getAsJsonObject("type_row").get(type).getAsInt());
  if(a.val("max_hp")>0&&(type.equals("PLAYER")||type.equals("MONSTER"))){float[] knots=net.get("encoder.tables.knots_F"),w=net.get(t.getAsJsonObject("fraction").getAsJsonObject(type).get("param").getAsString());float fraction=(float)a.val("hp")/a.val("max_hp");for(int i=0;i<knots.length-1;i++){float v=Math.max(0,Math.min(1,(fraction-knots[i])/(knots[i+1]-knots[i])));for(int d=0;d<256;d++)x[d]+=v*w[i*256+d];}}
  if(type.equals("ROOM")){outlook.apply(this,a.bags,x);if(a.containsKey("root0"))Route.root(this,a,x);}
  String k="encoder.mixer."+type+".";float[] y=net.linear(net.norm(x,k+"0"),k+"1");for(int i=0;i<y.length;i++)y[i]=CombatNet.gelu(y[i]);CombatNet.add(x,net.linear(y,k+"3"));return x;
 }
 int content(Tok a){int id=a.val("card_id"),u=a.val("upgrades")>0?1:0,cost=a.val("cost");a.v("ctype",(int)net.get("featurizer.ctype")[id]).v("ctarget",(int)net.get("featurizer.ctarget")[id*2+u]).v("cost_kind",cost==-1?1:cost==-2?2:0).v(u>0?"id_upgraded":"id_base",id);
  int hits=1;for(int i=0;i<27;i++){int k=id*27+i,s=(int)net.get("featurizer.eff_src")[k];if(s==0)continue;int v=s==1?a.val("base_damage"):s==2?a.val("base_block"):s==3?a.val("magic"):(int)net.get("featurizer.eff_const")[k*2+u];a.v("effects"+i,v);if(i==1)hits=v;if(a.val("loc")==1){if(i==0)a.v("dmg_live",a.val("damage"));if(i==2)a.v("blk_live",a.val("block"));}}
  for(int i=0;i<15;i++)a.v("effect_flags"+i,(int)net.get("featurizer.eff_flag")[id*15+i]);return hits;
 }
 float[] score(List<Tok> list){return run(list,null);}
 float[] run(List<Tok> list,java.util.function.BooleanSupplier stop){return evaluate(list,stop,stop!=null);}
 float[] evaluate(List<Tok> list,java.util.function.BooleanSupplier stop,boolean critic){if(stop!=null&&stop.getAsBoolean())throw new java.util.concurrent.CancellationException();int n=list.size();float[][] x=new float[n][];byte[][] rel=new byte[n][n];int[] acts=new int[n];int count=0;
  for(int i=0;i<n;i++){Tok a=list.get(i);x[i]=embed(a);if(a.label!=null)acts[count++]=i;for(int j=0;j<n;j++)if(i!=j){Tok b=list.get(j);if(a.cr>0&&a.cr==b.cr)rel[i][j]=1;if(a.src>0&&a.src==b.src)rel[i][j]|=(a.label==null)!=(b.label==null)?2:a.label!=null?4:0;}}
  return net.score(x,rel,0,Arrays.copyOf(acts,count),branch(list.get(0)),!critic?-1:list.get(0).val("decision_kind"),stop);}
}
