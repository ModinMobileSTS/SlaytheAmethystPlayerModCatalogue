package apocheck;
import java.io.*;
import java.nio.*;
import java.util.*;
import java.util.zip.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

final class CombatNet {
 final Map<String,float[]> weights=new HashMap<>();
 static final Pattern SHAPE=Pattern.compile("'shape': *\\(([^)]*)\\)");
 final boolean macro;
 CombatNet(ZipFile zip,String model) throws IOException {macro=model.equals("w_p3c10");
  try(ZipInputStream in=new ZipInputStream(new BufferedInputStream(zip.getInputStream(zip.getEntry("ApotheosisAgent/models/"+model+"/agent.npz")),65536))){
   DataInputStream data=new DataInputStream(in);ZipEntry e;int total=0;byte[] buf=new byte[32768];
   while((e=in.getNextEntry())!=null){
    String file=e.getName();if(!file.endsWith(".npy"))continue;
    String name=file.substring(0,file.length()-4);
    if(!(macro&&name.startsWith("w_tower.blocks.")||name.startsWith("v.")||name.startsWith("w.")||name.startsWith("trunk.")||name.equals("w_pi.weight")||name.startsWith("encoder.")||name.startsWith("featurizer.")))continue;
    data.readFully(buf,0,8);if(buf[0]!=(byte)147||buf[6]!=1)throw new IOException("NPY version "+name);
    int h=Short.reverseBytes(data.readShort())&65535;if(h>buf.length)throw new IOException("header");data.readFully(buf,0,h);
    String meta=new String(buf,0,h,StandardCharsets.US_ASCII);Matcher shape=SHAPE.matcher(meta);
    boolean integer=meta.contains("<i8");if((!meta.contains("<f4")&&!integer)||meta.contains("True")||!shape.find())throw new IOException(name+meta);
    int n=1;for(String dim:shape.group(1).split(","))if(!dim.trim().isEmpty())n=Math.multiplyExact(n,Integer.parseInt(dim.trim()));
    if(n<=0||n>1000000||(total+=n)>20000000)throw new IOException("size "+name);
    float[] w=new float[n];FloatBuffer fb=ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
    if(integer){for(int i=0;i<n;i++)w[i]=Long.reverseBytes(data.readLong());}else for(int p=0;p<n;){int count=Math.min(n-p,fb.capacity());data.readFully(buf,0,count*4);fb.clear();fb.get(w,p,count);p+=count;}
    if(data.read()!=-1)throw new IOException("unexpected length "+name);weights.put(name,w);
   }
  }
 }
 float[] get(String key){float[] a=weights.get(key);if(a==null)throw new IllegalStateException(key);return a;}
 float[] norm(float[] x,String name){float[] w=get(name+".weight"),b=get(name+".bias"),out=new float[256];double mu=0,var=0;for(float v:x)mu+=v;mu/=256;for(float v:x)var+=(v-mu)*(v-mu);double scale=1/Math.sqrt(var/256+1e-5);for(int i=0;i<256;i++)out[i]=(float)((x[i]-mu)*scale*w[i]+b[i]);return out;}
 static float dot(float[] x,int a,float[] y,int b,int n){float s=0;for(int i=0;i<n;i++)s+=x[a+i]*y[b+i];return s;}
 float[] linear(float[] x,String name){float[] w=get(name+".weight"),y=get(name+".bias").clone();if(w.length!=x.length*y.length)throw new IllegalStateException(name);for(int j=0;j<y.length;j++)y[j]+=dot(w,j*x.length,x,0,x.length);return y;}
 static void add(float[] x,float[] y){for(int j=0;j<x.length;j++)x[j]+=y[j];}
 static float gelu(float x){double a=Math.abs(x)*0.7071067811865476,t=1/(1+.3275911*a);double erf=1-(((((1.061405429*t-1.453152027)*t)+1.421413741)*t-.284496736)*t+.254829592)*t*Math.exp(-a*a);return (float)(.5*x*(1+Math.copySign(erf,x)));}
 float[] score(float[][] input,byte[][] relations,int global,int[] actions,int group,int valueKind,java.util.function.BooleanSupplier stop){
  int n=input.length;float[][] x=new float[n][],q=new float[n][];for(int i=0;i<n;i++)x[i]=input[i].clone();
  boolean tower=macro&&valueKind>=0;
  for(int layer=0;layer<(tower?10:8);layer++){
   if(stop!=null&&stop.getAsBoolean())throw new java.util.concurrent.CancellationException();
   if(layer==8)for(int i=0;i<n;i++)x[i]=norm(x[i],"trunk.ln");
   String k=layer<8?"trunk.blocks."+layer+".":"w_tower.blocks."+(layer-8)+".";
   float[] same=get(k+"beta_same"),src=get(k+"beta_src"),sib=get(k+"beta_sib");
   for(int i=0;i<n;i++)q[i]=linear(norm(x[i],k+"ln1"),k+"qkv");
   float[] p=new float[n];
   for(int i=0;i<n;i++){
    float[] a=new float[256];
    for(int h=0;h<8;h++){
     int off=h*32;float max=Float.NEGATIVE_INFINITY,sum=0;
     for(int j=0;j<n;j++){
      int r=relations[i][j];p[j]=dot(q[i],off,q[j],256+off,32)*.1767766953f+((r&1)!=0?same[h]:0)+((r&2)!=0?src[h]:0)+((r&4)!=0?sib[h]:0);max=Math.max(max,p[j]);
     }
     for(int j=0;j<n;j++)sum+=(p[j]=(float)Math.exp(p[j]-max));
     for(int j=0;j<n;j++){float prob=p[j]/sum;for(int d=off;d<off+32;d++)a[d]+=prob*q[j][512+d];}
    }
    add(x[i],linear(a,k+"proj"));float[] m=linear(norm(x[i],k+"ln2"),k+"mlp.0");for(int d=0;d<m.length;d++)m[d]=gelu(m[d]);add(x[i],linear(m,k+"mlp.2"));
   }
  }
  if(valueKind>=0){float[] h=linear(tower?x[1]:norm(x[1],"trunk.ln"),tower?"w.0":"v.0");for(int i=0;i<h.length;i++)h[i]=gelu(h[i]);float v=linear(h,tower?"w.2":"v.2")[valueKind];if(!Float.isFinite(v))throw new IllegalStateException("value");return new float[]{v};}
  float[] g=norm(x[global],"trunk.ln"),w=get("w_pi.weight"),out=new float[actions.length];
  for(int j=0;j<actions.length;j++){float[] y=norm(x[actions[j]],"trunk.ln");for(int d=0;d<256;d++)out[j]+=g[d]*dot(w,group*65536+d*256,y,0,256);out[j]/=16;if(!Float.isFinite(out[j]))throw new IllegalStateException("nonfinite");}return out;
 }
}
