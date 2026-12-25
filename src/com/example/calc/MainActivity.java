package com.example.calc;
import android.app.*; import android.content.*; import android.graphics.*;
import android.graphics.drawable.*; import android.os.*; import android.content.ClipboardManager; import android.content.ClipData; import android.view.*; import android.widget.*;
import java.util.*;
public class MainActivity extends Activity implements View.OnClickListener, DialogInterface.OnClickListener, View.OnLongClickListener, Runnable {
    String input=""; boolean justEval=false, deg=true, light=false;
    TextView expr, preview, hist, degBtn;
    ArrayList<String> history=new ArrayList<String>(); SharedPreferences sp;
    int BG,NUM,NUMT,SCIBG; String ps; int pi;
    int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(r);return g;}
    protected void onCreate(Bundle s){super.onCreate(s);
        sp=getSharedPreferences("calc",MODE_PRIVATE);
        light=sp.getBoolean("light",false); deg=sp.getBoolean("deg",true);
        String h=sp.getString("history",""); if(!h.isEmpty())history.addAll(Arrays.asList(h.split("\n")));
        splash();}
    void splash(){
        LinearLayout r=new LinearLayout(this);r.setOrientation(1);r.setGravity(Gravity.CENTER);
        r.setBackgroundColor(light?Color.WHITE:Color.rgb(11,15,20));
        TextView logo=new TextView(this);logo.setText("Optimux Math");logo.setTextSize(42);
        logo.setTypeface(null,Typeface.BOLD);logo.setTextColor(Color.rgb(255,149,0));logo.setGravity(Gravity.CENTER);
        TextView sub=new TextView(this);sub.setText("Fast  •  Scientific  •  Optimized");sub.setTextSize(14);
        sub.setTextColor(Color.rgb(150,160,170));sub.setGravity(Gravity.CENTER);
        r.addView(logo);r.addView(sub);setContentView(r);
        new Handler().postDelayed(this,900);}
    public void run(){build();}
    void build(){
        BG=light?Color.rgb(245,246,248):Color.rgb(11,15,20);
        NUM=light?Color.WHITE:Color.rgb(38,44,52);
        NUMT=light?Color.rgb(20,24,30):Color.WHITE;
        SCIBG=light?Color.rgb(235,238,242):Color.rgb(24,30,38);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);
        root.setPadding(dp(16),dp(18),dp(16),dp(16));
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=new TextView(this);title.setText("Optimux");title.setTextSize(20);
        title.setTypeface(null,Typeface.BOLD);title.setTextColor(Color.rgb(255,149,0));
        top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        degBtn=chip(deg?"DEG":"RAD","DEG");top.addView(degBtn);
        top.addView(chip(light?"Dark":"Light","THEME"));top.addView(chip("History","HISTORY"));
        root.addView(top);
        LinearLayout top2=new LinearLayout(this);top2.setGravity(Gravity.END);top2.setPadding(0,dp(8),0,0);
        top2.addView(chip("Convert","CONVERT"));top2.addView(chip("About","ABOUT"));root.addView(top2);
        hist=new TextView(this);hist.setGravity(Gravity.END);hist.setTextSize(15);
        hist.setTextColor(Color.rgb(130,140,150));hist.setPadding(0,dp(18),0,0);
        hist.setText(history.isEmpty()?"":history.get(0));hist.setTag("HISTORY");hist.setOnClickListener(this);
        root.addView(hist);
        expr=new TextView(this);expr.setGravity(Gravity.END);expr.setSingleLine(true);
        expr.setTextColor(Color.rgb(150,160,170));expr.setTextSize(32);root.addView(expr);
        preview=new TextView(this);preview.setGravity(Gravity.END);preview.setSingleLine(true);
        preview.setTextColor(NUMT);preview.setTextSize(44);preview.setTypeface(null,Typeface.BOLD);
        preview.setOnLongClickListener(this);root.addView(preview);
        root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1));
        root.addView(sciRow(new String[]{"(",")","√","π","sin","cos"}));
        root.addView(sciRow(new String[]{"tan","log","ln","x²","^","e"}));
        String[][] rows={{"AC","⌫","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"±","0",".","="}};
        for(String[] row:rows){LinearLayout line=new LinearLayout(this);
            for(String k:row){
                boolean orange=k.equals("÷")||k.equals("×")||k.equals("−")||k.equals("+");
                boolean grey=k.equals("AC")||k.equals("⌫")||k.equals("%");
                int c=k.equals("=")?Color.rgb(7,160,70):orange?Color.rgb(255,149,0):grey?Color.rgb(190,195,200):NUM;
                int tc=(orange||k.equals("="))?Color.WHITE:grey?Color.rgb(20,24,30):NUMT;
                Button btn=makeBtn(k,24,tc);btn.setBackground(bg(c,dp(18)));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(64),1);
                lp.setMargins(dp(4),dp(4),dp(4),dp(4));btn.setLayoutParams(lp);line.addView(btn);}
            root.addView(line);}
        setContentView(root);refresh();}
    TextView chip(String s,String tag){TextView t=new TextView(this);t.setText(s);t.setTextSize(13);
        t.setTextColor(Color.rgb(255,149,0));t.setPadding(dp(10),dp(6),dp(10),dp(6));
        t.setBackground(bg(SCIBG,dp(20)));t.setTag(tag);t.setOnClickListener(this);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(dp(4),0,0,0);
        t.setLayoutParams(lp);return t;}
    LinearLayout sciRow(String[] keys){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER);
        for(String k:keys){Button sb=makeBtn(k,15,Color.rgb(255,149,0));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(50),dp(50));
            lp.setMargins(dp(2),dp(4),dp(2),dp(4));sb.setLayoutParams(lp);
            sb.setBackground(bg(SCIBG,dp(25)));line.addView(sb);}return line;}
    Button makeBtn(String k,int size,int tc){Button btn=new Button(this);btn.setText(k);
        btn.setTextSize(size);btn.setTextColor(tc);btn.setAllCaps(false);btn.setPadding(0,0,0,0);
        btn.setTag(k);btn.setOnClickListener(this);return btn;}
    public void onClick(View v){String k=(String)v.getTag();
        if(k.equals("DEG")){deg=!deg;sp.edit().putBoolean("deg",deg).apply();degBtn.setText(deg?"DEG":"RAD");refresh();}
        else if(k.equals("THEME")){light=!light;sp.edit().putBoolean("light",light).apply();build();}
        else if(k.equals("HISTORY"))showHistory();
        else if(k.equals("CONVERT"))showConvert();
        else if(k.equals("ABOUT"))showAbout();
        else press(k);}
    public boolean onLongClick(View v){
        String s=preview.getText().toString().replace("=","");
        if(s.isEmpty())return true;
        ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("answer",s));
        Toast.makeText(this,"Copied "+s,0).show();return true;}
    public void onClick(DialogInterface d,int w){
        if(convertMode){convertMode=false;
            if(w>=0){double v=curVal();String res=fmt(convert(w,v));
            history.add(0,fmt(v)+" "+convNames[w]+" = "+res);
            sp.edit().putString("history",join()).apply();hist.setText(history.get(0));
            input=res;justEval=true;refresh();}return;}
        if(w==-2){history.clear();sp.edit().remove("history").apply();hist.setText("");}
        else if(w>=0){String s=history.get(w);input=s.substring(s.lastIndexOf("=")+2);justEval=true;refresh();}}
    void press(String k){
        try{Vibrator vb=(Vibrator)getSystemService(VIBRATOR_SERVICE);vb.vibrate(15);}catch(Exception e){}
        if(k.equals("AC")){input="";justEval=false;}
        else if(k.equals("⌫")){if(!input.isEmpty())input=input.substring(0,input.length()-1);justEval=false;}
        else if(k.equals("=")){try{String res=fmt(eval(input));
            history.add(0,input+" = "+res);if(history.size()>50)history.remove(50);
            sp.edit().putString("history",join()).apply();hist.setText(history.get(0));
            input=res;justEval=true;}catch(Exception e){preview.setText("Error");return;}}
        else if(k.equals("±"))input=input.startsWith("-")?input.substring(1):"-"+input;
        else{String add=(k.equals("sin")||k.equals("cos")||k.equals("tan")||k.equals("log")||k.equals("ln"))?k+"(":
            k.equals("√")?"√(":k.equals("x²")?"^2":k;
            if(justEval&&Character.isDigit(k.charAt(0)))input="";justEval=false;input+=add;}
        refresh();}
    double curVal(){try{return eval(input);}catch(Exception e){return 0;}}
    String[] convNames={"km → mile","mile → km","kg → lb","lb → kg","°C → °F","°F → °C","m → ft","ft → m","L → gallon","USD → NGN (×1500)","NGN → USD (÷1500)"};
    void showConvert(){
        String[] items=new String[convNames.length];double v=curVal();
        for(int i=0;i<items.length;i++)items[i]=convNames[i]+"   = "+fmt(convert(i,v));
        new AlertDialog.Builder(this).setTitle("Convert "+fmt(v))
        .setItems(items,this).setPositiveButton("Close",null).show();
        convertMode=true;}
    boolean convertMode=false;
    double convert(int i,double v){
        double[] f={0.621371,1.60934,2.20462,0.453592,0,0,3.28084,0.3048,0.264172,1500,0.0006667};
        if(i==4)return v*9/5+32; if(i==5)return (v-32)*5/9; return v*f[i];}
    void showAbout(){
        new AlertDialog.Builder(this).setTitle("Optimux Math " + appVersion())
        .setMessage("Scientific calculator built in Termux.\n\nPrivacy: Optimux Math collects no data. History and settings stay only on your device. No internet, no ads, no tracking.\n\nTip: long-press the answer to copy it.")
        .setPositiveButton("OK",null).show();}
    String join(){StringBuilder s=new StringBuilder();for(String x:history){if(s.length()>0)s.append("\n");s.append(x);}return s.toString();}
    void showHistory(){if(history.isEmpty()){Toast.makeText(this,"No history yet",0).show();return;}
        new AlertDialog.Builder(this).setTitle("History")
        .setItems(history.toArray(new String[0]),this)
        .setNegativeButton("Clear",this).setPositiveButton("Close",null).show();}
    void refresh(){expr.setText(input.isEmpty()?"0":input);expr.setTextSize(input.length()>14?24:32);
        if(input.isEmpty()){preview.setText("");return;}
        try{String out="="+fmt(eval(input));preview.setText(out);preview.setTextSize(out.length()>14?28:out.length()>10?34:44);}catch(Exception e){preview.setText("");}}
    String fmt(double r){if(Double.isNaN(r)||Double.isInfinite(r))throw new RuntimeException();
        if(r==Math.floor(r)&&Math.abs(r)<1e15)return String.format(Locale.US,"%,d",(long)r);
        return String.format(Locale.US,"%.10f",r).replaceAll("0+$","").replaceAll("\\.$","");}
    double eval(String s){ps=s.replace(",","").replace("×","*").replace("÷","/").replace("−","-").replace("%","/100");pi=0;
        double r=pExpr();if(pi<ps.length())throw new RuntimeException();return r;}
    double pExpr(){double v=pTerm();while(pi<ps.length()&&(ps.charAt(pi)=='+'||ps.charAt(pi)=='-')){
        char o=ps.charAt(pi++);double r=pTerm();v=o=='+'?v+r:v-r;}return v;}
    double pTerm(){double v=pFactor();while(pi<ps.length()){
        if(ps.charAt(pi)=='*'||ps.charAt(pi)=='/'){char o=ps.charAt(pi++);double r=pFactor();v=o=='*'?v*r:v/r;}
        else if(ps.charAt(pi)=='('||ps.charAt(pi)=='π'||Character.isLetter(ps.charAt(pi)))v*=pFactor();
        else break;}return v;}
    double pFactor(){double v=pAtom();if(pi<ps.length()&&ps.charAt(pi)=='^'){pi++;v=Math.pow(v,pFactor());}return v;}
    double pAtom(){if(pi>=ps.length())throw new RuntimeException();
        if(ps.charAt(pi)=='-'){pi++;return -pAtom();}
        if(ps.charAt(pi)=='+'){pi++;return pAtom();}
        if(ps.charAt(pi)=='('){pi++;double v=pExpr();if(pi<ps.length()&&ps.charAt(pi)==')')pi++;return v;}
        if(ps.charAt(pi)=='π'){pi++;return Math.PI;}
        if(ps.startsWith("√",pi)){pi++;return Math.sqrt(pAtom());}
        if(Character.isLetter(ps.charAt(pi))){int st=pi;
            while(pi<ps.length()&&Character.isLetter(ps.charAt(pi)))pi++;
            String f=ps.substring(st,pi);if(f.equals("e"))return Math.E;
            double v=pAtom();double a=deg?Math.toRadians(v):v;
            if(f.equals("sin"))return Math.sin(a);if(f.equals("cos"))return Math.cos(a);
            if(f.equals("tan"))return Math.tan(a);if(f.equals("log"))return Math.log10(v);
            if(f.equals("ln"))return Math.log(v);throw new RuntimeException();}
        int st=pi;while(pi<ps.length()&&(Character.isDigit(ps.charAt(pi))||ps.charAt(pi)=='.'))pi++;
        return Double.parseDouble(ps.substring(st,pi));}

    private String appVersion() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (Exception e) { return ""; }
    }
}
