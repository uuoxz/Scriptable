package dev.scriptable.android;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import java.util.Random;

/** Bounded, offline procedural artwork; no WebView or remote resources. */
final class WallpaperScenes {
    static final String[] NAMES={"matrix","stars","snow","rain","particles","waves","aurora","orbit","clock","fireflies"};
    static boolean valid(String mode){for(String name:NAMES)if(name.equals(mode))return true;return false;}
    private final Random random=new Random();
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final float[] x=new float[180],y=new float[180],z=new float[180];
    private float time, touchX=.5f,touchY=.5f, impulse,offset=.5f;
    private int color=0xff80cbc4,background=0xff071018;
    private int count=100;private float speed=1;
    void seed(long seed){random.setSeed(seed);}
    void configure(int color,int bg,int count,float speed){this.color=color;this.background=bg;this.count=Math.max(10,Math.min(180,count));this.speed=Math.max(.25f,Math.min(3,speed));time=0;impulse=0;for(int i=0;i<x.length;i++){x[i]=random.nextFloat();y[i]=random.nextFloat();z[i]=.2f+.8f*random.nextFloat();}}
    void touch(float x,float y){touchX=x;touchY=y;impulse=1;}
    void offset(float value){offset=Math.max(0,Math.min(1,value));}
    private void tint(float alpha){p.setColor(color);p.setAlpha(Math.max(0,Math.min(255,(int)(alpha*255))));}
    private static float sin(float a){return (float)Math.sin(a);}
    private static float cos(float a){return (float)Math.cos(a);}
    private static float wrap(float a){return a-(float)Math.floor(a);}
    void draw(Canvas c,String mode,int w,int h,float dt){
        if(w<1||h<1)return;time+=Math.max(0,Math.min(.12f,dt))*speed;if(time>100000)time=0;impulse=Math.max(0,impulse-dt*1.5f);c.drawColor(background);float unit=Math.max(1,Math.min(w,h)/360f);p.setStyle(Paint.Style.FILL);p.setShader(null);
        switch(mode){
          case "waves":case "aurora":
            for(int k=0;k<5;k++){float mid=h*(.28f+k*.12f), amp=h*(.055f+k*.008f);path.reset();path.moveTo(0,h);for(int px=0;px<=w+16;px+=16){float q=px/(float)w;path.lineTo(px,mid+amp*sin(q*7+time*.9f+k*.8f)+amp*.45f*cos(q*13-time*.6f));}path.lineTo(w,h);path.close();if(mode.equals("aurora")){p.setShader(new LinearGradient(0,mid-amp,0,h,new int[]{(color&0xffffff)|0x66000000,(color&0xffffff)|0x03000000},null,Shader.TileMode.CLAMP));p.setAlpha(255);}else tint(.12f+k*.035f);c.drawPath(path,p);p.setShader(null);}break;
          case "orbit":
            float cx=w*(.5f+(offset-.5f)*.14f),cy=h*.5f;tint(.85f);c.drawCircle(cx,cy,15*unit,p);for(int i=0;i<7;i++){float r=(i+1)*Math.min(w,h)/17f,a=time*(.9f-i*.08f)+i*1.8f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(unit);tint(.25f);c.drawOval(cx-r,cy-r*.62f,cx+r,cy+r*.62f,p);p.setStyle(Paint.Style.FILL);tint(.85f);c.drawCircle(cx+r*cos(a),cy+r*.62f*sin(a),(3+i*.4f)*unit,p);}break;
          case "clock":
            java.util.Calendar cal=java.util.Calendar.getInstance();float r=Math.min(w,h)*.32f,cx2=w*.5f,cy2=h*.5f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2*unit);tint(.3f);c.drawCircle(cx2,cy2,r,p);for(int i=0;i<60;i++){float a=i*(float)Math.PI/30;float inner=r-(i%5==0?12:5)*unit;tint(i%5==0?.8f:.3f);c.drawLine(cx2+inner*sin(a),cy2-inner*cos(a),cx2+r*sin(a),cy2-r*cos(a),p);}float sec=cal.get(java.util.Calendar.SECOND)+cal.get(java.util.Calendar.MILLISECOND)/1000f,min=cal.get(java.util.Calendar.MINUTE)+sec/60f,hr=cal.get(java.util.Calendar.HOUR)+min/60f;hand(c,cx2,cy2,r*.5f,hr/12,5*unit);hand(c,cx2,cy2,r*.74f,min/60,3*unit);hand(c,cx2,cy2,r*.88f,sec/60,unit);p.setStyle(Paint.Style.FILL);tint(1);c.drawCircle(cx2,cy2,4*unit,p);break;
          default:
            for(int i=0;i<count;i++){float u=x[i],v=y[i],d=z[i],xx,yy;switch(mode){
              case "rain":xx=wrap(u+time*.016f*d)*w;yy=wrap(v+time*(.25f+.35f*d))*h;tint(.18f+.5f*d);p.setStrokeWidth(unit*d);c.drawLine(xx,yy,xx-7*unit*d,yy-35*unit*d,p);break;
              case "snow":xx=wrap(u+.035f*sin(time*d+i))*w;yy=wrap(v+time*.045f*d)*h;tint(.3f+.65f*d);c.drawCircle(xx,yy,(1+3*d)*unit,p);break;
              case "stars":float depth=wrap(v+time*.12f*d);float a=u*6.283185f;xx=w*.5f+cos(a)*depth*w*.75f;yy=h*.5f+sin(a)*depth*h*.75f;tint(.15f+.8f*depth);c.drawCircle(xx,yy,(.6f+depth*2.3f)*unit,p);break;
              default:xx=wrap(u+.045f*sin(time*d+i)+time*.009f*d)*w;yy=wrap(v+.06f*cos(time*d+i)+time*.008f*d)*h;float dx=xx-touchX*w,dy=yy-touchY*h,dist=(float)Math.sqrt(dx*dx+dy*dy);float kick=impulse*Math.max(0,1-dist/(120*unit));if(dist>1){xx+=dx/dist*kick*35*unit;yy+=dy/dist*kick*35*unit;}float glow=.5f+.45f*sin(time*2*d+i);tint(mode.equals("fireflies")?glow:.5f+.4f*d);c.drawCircle(xx,yy,(1+2*d)*unit,p);if(mode.equals("fireflies")){tint(glow*.13f);c.drawCircle(xx,yy,(5+4*d)*unit,p);}break;
            }}break;
        }
        p.setAlpha(255);p.setStyle(Paint.Style.FILL);p.setShader(null);
    }
    private void hand(Canvas c,float x,float y,float r,float fraction,float width){float a=fraction*6.283185f;p.setStrokeWidth(width);tint(.95f);c.drawLine(x,y,x+r*sin(a),y-r*cos(a),p);}
}
