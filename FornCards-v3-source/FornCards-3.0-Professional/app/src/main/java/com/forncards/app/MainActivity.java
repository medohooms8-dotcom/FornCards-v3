package com.forncards.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import org.json.*;
import java.io.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int NAVY=0xFF082653, BLUE=0xFF1260D6, GOLD=0xFFFFB91E, BG=0xFFF3F6FC, INK=0xFF172B4D, MUTED=0xFF71819A, GREEN=0xFF079B79, RED=0xFFD83B45;
    private DB db; private LinearLayout root,body; private String page="home", searchTerm=""; private int selectedCard=-1; private static final int REQ_BACKUP=701, REQ_RESTORE=702, REQ_PDF=703, REQ_IMPORT=704; private String pendingPdf=""; private boolean darkMode;
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(NAVY);getWindow().setNavigationBarColor(NAVY);db=new DB();darkMode=getPreferences(0).getBoolean("dark",false); if(!getPreferences(0).getBoolean("pin_enabled",false)){show("home");}else{showPinUnlock();}}
    private int blend(int color,float factor){return Color.rgb(Math.min(255,(int)(Color.red(color)*factor)),Math.min(255,(int)(Color.green(color)*factor)),Math.min(255,(int)(Color.blue(color)*factor)));}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(darkMode?(color==INK?Color.WHITE:(color==MUTED?0xFFB8C5D8:color)):color);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_RTL);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
    private LinearLayout.LayoutParams lp(int w,int h){
        int width=w>0?dp(w):w, height=h>0?dp(h):h;
        return new LinearLayout.LayoutParams(width,height);
    }
    private TextView btn(String s,int color){TextView v=txt(s,15,Color.WHITE,true);v.setGravity(Gravity.CENTER);v.setPadding(14,14,14,14);v.setBackground(shape(color,16));v.setClickable(true);v.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View view,android.view.MotionEvent event){if(event.getAction()==android.view.MotionEvent.ACTION_DOWN)view.animate().scaleX(.97f).scaleY(.97f).setDuration(70).start();else if(event.getAction()==android.view.MotionEvent.ACTION_UP||event.getAction()==android.view.MotionEvent.ACTION_CANCEL)view.animate().scaleX(1f).scaleY(1f).setDuration(90).start();return false;}});return v;}
    private int giveId,give,range=0;private String pinTyped="";
    private int paper(){return darkMode?0xFF1B2A40:Color.WHITE;}
    private TextView mid(String s,int size,int color){TextView t=txt(s,size,color,true);t.setGravity(Gravity.CENTER);return t;}
    private TextView card(String s,int size,int fill,int color){TextView t=mid(s,size,color);t.setPadding(dp(6),dp(10),dp(6),dp(10));t.setBackground(shape(fill,dp(14)));t.setElevation(dp(2));return t;}
    private void put(View v,LinearLayout.LayoutParams p){body.addView(v,p);}
    private final int[] COLORS={0xFF1260D6,0xFFF7941D,0xFF079B79};
    private void put(View v){LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(10);body.addView(v,p);}
    private void cell(LinearLayout r,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(dp(4),0,dp(4),0);r.addView(v,p);}
    private CharSequence logo(){SpannableString x=new SpannableString("FornCards");x.setSpan(new android.text.style.ForegroundColorSpan(GOLD),4,9,0);return x;}
    private void show(String p){
        page=p;root=col();root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);root.setBackgroundColor(NAVY);setContentView(root);
        LinearLayout bar=row();bar.setPadding(dp(14),dp(10),dp(14),dp(10));
        TextView right=mid(p.equals("home")?"☰":"→",24,Color.WHITE);bar.addView(right,lp(40,40));right.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(page.equals("home")?"settings":"home");}});
        String name=p.equals("cards")?"البطاقات":p.equals("ops")||p.equals("give")?"صرف العيش":p.equals("reports")?"التقارير":p.equals("history")?"سجل العمليات":p.equals("settings")?"الإعدادات":p.equals("audit")?"سجل المراجعة":"";
        TextView head=mid(name,20,Color.WHITE);if(p.equals("home")){head.setText(logo());head.setTextSize(24);head.setTypeface(null,Typeface.BOLD_ITALIC);}
        bar.addView(head,new LinearLayout.LayoutParams(0,-2,1));
        TextView left=mid(p.equals("home")?"🔔":"🥖",22,Color.WHITE);bar.addView(left,lp(40,40));left.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show("history");}});
        root.addView(bar,lp(-1,-2));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackground(shape(darkMode?0xFF101827:BG,dp(18)));body=col();body.setPadding(dp(12),dp(12),dp(12),dp(16));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        switch(p){case"home":home();break;case"cards":cards();break;case"ops":operations();break;case"give":giveScreen();break;case"history":history();break;case"reports":reports();break;case"settings":settings();break;case"audit":audit();break;}
        LinearLayout nav=row();nav.setPadding(dp(4),dp(6),dp(4),dp(6));
        addNav(nav,"🏠\nالرئيسية","home");addNav(nav,"💳\nالبطاقات","cards");addNav(nav,"🧺\nالصرف","ops");addNav(nav,"📊\nالتقارير","reports");addNav(nav,"⚙️\nالإعدادات","settings");
        root.addView(nav,lp(-1,-2));
    }
    @Override public void onBackPressed(){if(body==null||page.equals("home")||pinTyped==null)super.onBackPressed();else show(page.equals("give")?"ops":"home");}
    private String title(String p){switch(p){case"cards":return"إدارة بطاقات التموين والعملاء";case"ops":return"تسجيل صرف الخبز";case"history":return"سجل عمليات الصرف";case"reports":return"التقارير والإحصائيات";case"settings":return"إعدادات التطبيق";default:return"إدارة المخبز بسهولة";}}
    private void addNav(LinearLayout n,String s,String dest){TextView v=mid(s,11,page.equals(dest)?GOLD:Color.WHITE);n.addView(v,new LinearLayout.LayoutParams(0,-2,1));v.setOnClickListener(new View.OnClickListener(){public void onClick(View w){show(dest);}});}
    private void section(String s){TextView t=txt(s,17,INK,true);t.setPadding(2,16,2,10);body.addView(t);}
    private void stat(String a,String b,String c){
        LinearLayout x=col();x.setPadding(15,14,15,14);x.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,18));x.setElevation(3);
        TextView label=txt(a,12,MUTED,true);TextView value=txt(b,24,NAVY,true);TextView note=txt(c,10,GREEN,false);
        x.addView(label);LinearLayout.LayoutParams vp=lp(-1,-2);vp.topMargin=5;x.addView(value,vp);LinearLayout.LayoutParams np=lp(-1,-2);np.topMargin=3;x.addView(note,np);
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=10;body.addView(x,p);
    }
    private void home(){
        TextView hero=card("مرحباً بك  🌾🔥\nفي نظام إدارة المخبز",20,0xFF7A360C,Color.WHITE);hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xFF8A3D0C,NAVY}));hero.setMinHeight(dp(96));put(hero);
        LinearLayout a=row(),b=row();
        cell(a,card("🥖\n"+db.count("SELECT COALESCE(SUM(qty),0) FROM ops",null)+"\nإجمالي الأرغفة",15,BLUE,Color.WHITE));cell(a,card("💳\n"+db.countCards()+"\nإجمالي البطاقات",15,GREEN,Color.WHITE));
        cell(b,card("✅\n"+db.todayLoaves()+"\nصرف اليوم",15,0xFFF7941D,Color.WHITE));cell(b,card("📊\n"+db.todayCount()+"\nعملية اليوم",15,0xFF7A3DB8,Color.WHITE));
        put(a);put(b);put(mid("—  الخدمات الرئيسية  —",16,INK));
        String[][] m={{"cards","💳\nالبطاقات"},{"cards","👥\nالعملاء"},{"ops","🧺\nالصرف"},{"history","🕘\nالسجل"},{"reports","📈\nالتقارير"},{"settings","⚙️\nالإعدادات"}};
        LinearLayout r=null;for(int i=0;i<6;i++){if(i%3==0){r=row();put(r);}String dest=m[i][0];TextView t=card(m[i][1],14,paper(),INK);cell(r,t);t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(dest);}});}
    }
    private void addDashboardTile(LinearLayout parent,String label,String value,String symbol,int color){
        LinearLayout tile=col();tile.setPadding(12,13,12,13);tile.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{color,blend(color,0.78f)}));tile.setElevation(3);
        LinearLayout top=row();TextView ic=txt(symbol,20,Color.WHITE,true);ic.setGravity(Gravity.CENTER);top.addView(ic);TextView cap=txt(label,11,Color.WHITE,true);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.leftMargin=6;top.addView(cap,cp);tile.addView(top);
        TextView v=txt(value,24,Color.WHITE,true);v.setPadding(0,6,0,0);tile.addView(v);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(4,4,4,4);parent.addView(tile,p);
    }
    private void addGridAction(LinearLayout parent,String symbol,String label,String dest,int color){
        LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(8,13,8,13);tile.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,15));tile.setElevation(2);
        TextView ic=txt(symbol,23,color,true);ic.setGravity(Gravity.CENTER);ic.setBackground(shape(darkMode?0xFF263A56:0xFFEAF2FF,13));ic.setPadding(12,7,12,7);tile.addView(ic);
        TextView t=txt(label,12,INK,true);t.setGravity(Gravity.CENTER);t.setPadding(0,7,0,0);tile.addView(t);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(4,4,4,4);parent.addView(tile,p);tile.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(dest);}});
    }
    private void addMiniStat(LinearLayout parent,String label,String value,String symbol,int color){
        LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(7,12,7,12);tile.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,16));tile.setElevation(2);
        TextView icon=txt(symbol,19,color,true);icon.setGravity(Gravity.CENTER);TextView val=txt(value,20,NAVY,true);val.setGravity(Gravity.CENTER);TextView cap=txt(label,10,MUTED,true);cap.setGravity(Gravity.CENTER);
        tile.addView(icon);tile.addView(val);tile.addView(cap);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=4;p.rightMargin=4;parent.addView(tile,p);
    }
    private void addHomeAction(String icon,String title,String desc,String dest,int color){
        LinearLayout item=row();item.setPadding(13,13,13,13);item.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,16));item.setElevation(2);
        TextView badge=txt(icon,21,color,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(darkMode?0xFF263A56:0xFFEAF2FF,14));badge.setPadding(12,10,12,10);
        item.addView(badge);LinearLayout labels=col();labels.addView(txt(title,15,INK,true));TextView d=txt(desc,10,MUTED,false);d.setMaxLines(2);labels.addView(d);
        LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(0,-2,1);lp2.leftMargin=12;item.addView(labels,lp2);
        TextView arrow=txt("‹",24,MUTED,true);arrow.setGravity(Gravity.CENTER);item.addView(arrow);
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=9;body.addView(item,p);item.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(dest);}});
    }
    private void info(String s){TextView t=txt(s,12,MUTED,false);t.setPadding(15,14,15,14);t.setBackground(shape(darkMode?0xFF1B2A40:0xFFEAF0F8,15));body.addView(t);}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextDirection(View.TEXT_DIRECTION_RTL);e.setTextSize(15);e.setPadding(12,8,12,8);return e;}
    private void cards(){
        section("البطاقات");
        EditText search=field("ابحث بالاسم أو رقم البطاقة...");search.setText(searchTerm);search.setBackground(shape(Color.WHITE,18));search.setPadding(14,10,14,10);body.addView(search,lp(-1,-2));
        TextView add=btn("＋  إضافة بطاقة جديدة",BLUE);add.setOnClickListener(new View.OnClickListener(){public void onClick(View v){cardDialog(-1);}});
        LinearLayout list=col();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(10);body.addView(list,p);body.addView(add,lp(-1,-2));
        Runnable refresh=new Runnable(){public void run(){list.removeAllViews();Cursor c=db.cards(search.getText().toString());while(c.moveToNext()){
            int id=c.getInt(0);String n=c.getString(1),num=c.getString(2);int mem=c.getInt(3),quota=c.getInt(4);
            LinearLayout item=col();item.setPadding(13,12,13,12);item.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,17));item.setElevation(2);
            LinearLayout top=row();TextView avatar=txt("👤",22,BLUE,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(0xFFEAF2FF,30));avatar.setPadding(9,7,9,7);top.addView(avatar);
            LinearLayout info=col();TextView nm=txt(n,15,INK,true);info.addView(nm);TextView number=txt("رقم البطاقة: "+(num.isEmpty()?"غير مسجل":num),11,MUTED,false);info.addView(number);
            LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,-2,1);ip.leftMargin=10;top.addView(info,ip);
            TextView active=txt("نشطة",10,GREEN,true);active.setGravity(Gravity.CENTER);active.setPadding(8,5,8,5);active.setBackground(shape(0xFFDDF7E9,20));top.addView(active);item.addView(top);
            TextView details=txt("الأفراد: "+mem+"     الحصة اليومية المسجلة: "+quota+" رغيف",11,MUTED,false);details.setPadding(0,9,0,5);item.addView(details);
            LinearLayout actions=row();TextView detail=btn("التفاصيل",NAVY),edit=btn("تعديل",BLUE),del=btn("حذف",RED);
            LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,-2,1);actions.addView(detail,ap);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-2,1);ep.setMargins(5,0,5,0);actions.addView(edit,ep);actions.addView(del,new LinearLayout.LayoutParams(0,-2,1));
            item.addView(actions);detail.setOnClickListener(new View.OnClickListener(){public void onClick(View v){cardReport(id);}});edit.setOnClickListener(new View.OnClickListener(){public void onClick(View v){cardDialog(id);}});del.setOnClickListener(new View.OnClickListener(){public void onClick(View v){confirmDelete(id,n);}});
            LinearLayout.LayoutParams ipar=lp(-1,-2);ipar.bottomMargin=9;list.addView(item,ipar);
        }c.close();if(list.getChildCount()==0)list.addView(txt("لا توجد بطاقات حتى الآن. أضف بطاقة جديدة للبدء.",13,MUTED,false));}};
        refresh.run();search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){searchTerm=s.toString();refresh.run();}public void afterTextChanged(Editable e){}});
    }
    private void cardDialog(int id){String name0="",num0="",mem0="",quota0="";if(id>0){Cursor c=db.card(id);if(c.moveToFirst()){name0=c.getString(1);num0=c.getString(2);mem0=""+c.getInt(3);quota0=""+c.getInt(4);}c.close();}LinearLayout box=col();EditText name=field("اسم صاحب البطاقة"),num=field("رقم البطاقة (اختياري)"),mem=field("عدد الأفراد"),quota=field("الحصة اليومية المسجلة بالأرغفة");name.setText(name0);num.setText(num0);mem.setInputType(2);quota.setInputType(2);mem.setText(mem0);quota.setText(quota0);box.addView(name);box.addView(num);box.addView(mem);box.addView(quota);new AlertDialog.Builder(MainActivity.this).setTitle(id>0?"تعديل بيانات البطاقة":"إضافة بطاقة تموين").setView(box).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{String n=name.getText().toString().trim();int m=Integer.parseInt(mem.getText().toString()),q=Integer.parseInt(quota.getText().toString());if(n.isEmpty()||m<1||q<1)throw new Exception();if(id>0)db.updateCard(id,n,num.getText().toString().trim(),m,q);else db.addCard(n,num.getText().toString().trim(),m,q);show("cards");}catch(Exception ex){toast("راجع الاسم وعدد الأفراد والحصة وأدخل أرقامًا صحيحة.");}}}).show();}
    private void confirmDelete(int id,String name){new AlertDialog.Builder(MainActivity.this).setTitle("حذف البطاقة").setMessage("هل تريد حذف بطاقة "+name+"؟ سيتم حذف سجل عملياتها المحلي أيضًا.").setNegativeButton("إلغاء",null).setPositiveButton("حذف",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){db.deleteCard(id);show("cards");}}).show();}
    private void operations(){
        EditText search=field("ابحث بالاسم أو رقم البطاقة...");search.setBackground(shape(Color.WHITE,dp(12)));put(search);LinearLayout list=col();put(list);
        Runnable refresh=new Runnable(){public void run(){list.removeAllViews();Cursor c=db.cards(search.getText().toString().trim());while(c.moveToNext()){int id=c.getInt(0);
            TextView t=card("👤  "+c.getString(1)+"\nرقم البطاقة: "+c.getString(2)+"\nالمتبقي اليوم: "+db.remainingToday(id)+" رغيف",15,paper(),INK);
            LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(8);list.addView(t,p);t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){giveId=id;give=10;show("give");}});}
            c.close();if(list.getChildCount()==0)list.addView(mid("لا توجد بطاقة مطابقة",14,MUTED));}};
        refresh.run();search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}public void onTextChanged(CharSequence a,int b,int c,int d){refresh.run();}public void afterTextChanged(Editable e){}});
    }
    private void giveScreen(){
        Cursor c=db.card(giveId);if(!c.moveToFirst()){c.close();return;}String name=c.getString(1);c.close();
        int left=Math.max(0,db.remainingToday(giveId));give=left==0?0:Math.max(1,Math.min(give,left));
        put(card("👤  "+name+"\nالمتبقي من الحصة: "+left+" رغيف",18,0xFFFDEBC0,0xFF172B4D));
        put(mid("عدد الأرغفة المصروفة",17,INK));
        LinearLayout r=row();r.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);r.setBackground(shape(paper(),dp(14)));r.setPadding(dp(8),dp(8),dp(8),dp(8));
        TextView minus=card("−",28,BLUE,Color.WHITE),value=mid(""+give,42,INK),plus=card("+",28,BLUE,Color.WHITE);
        r.addView(minus,lp(56,56));r.addView(value,new LinearLayout.LayoutParams(0,-2,1));r.addView(plus,lp(56,56));put(r);
        minus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){give--;show("give");}});plus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){give++;show("give");}});
        put(card(left==0?"لا توجد حصة متبقية اليوم":"✅ سيتم خصم "+give+" رغيف\nويبقى "+(left-give)+" رغيف",15,0xFFD3F1E8,0xFF084B35));
        if(left>0){TextView ok=card("✓ تأكيد الصرف",20,BLUE,Color.WHITE);put(ok);ok.setOnClickListener(new View.OnClickListener(){public void onClick(View v){v.setEnabled(false);if(give<=db.remainingToday(giveId)){db.addOperation(giveId,give);toast("تم الصرف");}show("ops");}});}
    }
    private void addOperation(){
        Cursor count=db.cards("");
        if(count.getCount()==0){count.close();toast("أضف بطاقة أولًا.");return;}
        count.close();

        LinearLayout box=col();
        box.setPadding(dp(8),dp(8),dp(8),dp(8));
        EditText search=field("ابحث باسم صاحب البطاقة أو رقمها...");
        search.setBackground(shape(darkMode?0xFF263A56:0xFFF0F3F8,16));
        search.setPadding(dp(13),dp(10),dp(13),dp(10));
        box.addView(search,lp(-1,-2));
        TextView label=txt("اختر البطاقة لإكمال عملية الصرف",12,MUTED,true);
        label.setPadding(0,dp(10),0,dp(7));
        box.addView(label);
        ScrollView scroll=new ScrollView(this);
        LinearLayout results=col();
        scroll.addView(results);
        box.addView(scroll,lp(-1,300));

        AlertDialog picker=new AlertDialog.Builder(MainActivity.this)
            .setTitle("البحث عن بطاقة")
            .setView(box)
            .setNegativeButton("إغلاق",null)
            .create();

        Runnable refresh=new Runnable(){public void run(){
            results.removeAllViews();
            Cursor c=db.cards(search.getText().toString().trim());
            while(c.moveToNext()){
                int id=c.getInt(0);
                String name=c.getString(1), number=c.getString(2);
                int quota=c.getInt(4), used=db.cardToday(id);
                int remaining=Math.max(0,quota-used);
                LinearLayout item=col();
                item.setPadding(dp(13),dp(11),dp(13),dp(11));
                item.setBackground(shape(darkMode?0xFF1B2A40:0xFFF7F9FC,15));
                TextView n=txt(name,15,INK,true);
                TextView no=txt("رقم البطاقة: "+(number.isEmpty()?"غير مسجل":number),11,MUTED,false);
                TextView rem=txt("المتبقي اليوم: "+remaining+" رغيف",12,remaining>0?GREEN:RED,true);
                item.addView(n);item.addView(no);item.addView(rem);
                LinearLayout.LayoutParams itemParams=lp(-1,-2);
                itemParams.bottomMargin=dp(7);
                results.addView(item,itemParams);
                item.setOnClickListener(new View.OnClickListener(){public void onClick(View v){picker.dismiss();showQuantityDialog(id,name,remaining);}});
            }
            c.close();
            if(results.getChildCount()==0){
                TextView empty=txt("لا توجد بطاقة مطابقة للبحث.",13,MUTED,false);
                empty.setPadding(dp(8),dp(15),dp(8),dp(15));
                results.addView(empty);
            }
        }};
        refresh.run();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}
            public void afterTextChanged(Editable e){}
        });
        picker.show();
        picker.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    private void showQuantityDialog(int cardId,String name,int remaining){
        if(remaining<1){toast("لا توجد حصة متبقية لهذه البطاقة اليوم.");return;}
        LinearLayout box=col();box.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView selected=txt("👤  "+name,17,NAVY,true);selected.setGravity(Gravity.CENTER);selected.setPadding(0,dp(8),0,dp(8));box.addView(selected);
        TextView rem=txt("المتبقي من الحصة اليومية: "+remaining+" رغيف",13,GREEN,true);rem.setGravity(Gravity.CENTER);rem.setPadding(0,dp(8),0,dp(8));rem.setBackground(shape(0xFFE4F7F0,14));box.addView(rem);
        TextView label=txt("عدد الأرغفة المصروفة",14,INK,true);label.setGravity(Gravity.CENTER);label.setPadding(0,dp(14),0,dp(6));box.addView(label);
        LinearLayout counter=row();counter.setGravity(Gravity.CENTER);counter.setPadding(0,dp(8),0,dp(8));
        final int[] quantity={Math.min(10,remaining)};
        TextView minus=btn("−",BLUE);minus.setTextSize(26);minus.setPadding(dp(18),dp(8),dp(18),dp(8));
        TextView value=txt(String.valueOf(quantity[0]),34,NAVY,true);value.setGravity(Gravity.CENTER);LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(0,-2,1);counter.addView(minus);counter.addView(value,vp);
        TextView plus=btn("+",BLUE);plus.setTextSize(26);plus.setPadding(dp(18),dp(8),dp(18),dp(8));counter.addView(plus);box.addView(counter);
        TextView remainingAfter=txt("سيتم خصم "+quantity[0]+" رغيف ويتبقى "+(remaining-quantity[0])+" رغيف",13,GREEN,true);remainingAfter.setGravity(Gravity.CENTER);remainingAfter.setPadding(dp(8),dp(12),dp(8),dp(12));remainingAfter.setBackground(shape(0xFFE0F5F1,14));box.addView(remainingAfter);
        Runnable update=new Runnable(){public void run(){value.setText(String.valueOf(quantity[0]));remainingAfter.setText("سيتم خصم "+quantity[0]+" رغيف ويتبقى "+(remaining-quantity[0])+" رغيف");}};
        minus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(quantity[0]>1){quantity[0]--;update.run();}}});
        plus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(quantity[0]<remaining){quantity[0]++;update.run();}}});
        new AlertDialog.Builder(MainActivity.this).setTitle("تأكيد كمية الصرف").setView(box).setNegativeButton("رجوع",null)
            .setPositiveButton("✓  تأكيد الصرف",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){int currentRemaining=db.remainingToday(cardId);if(quantity[0]<1||quantity[0]>currentRemaining){toast("تغير المتبقي. أعد اختيار البطاقة.");return;}db.addOperation(cardId,quantity[0]);toast("تم تسجيل صرف "+quantity[0]+" رغيف.");show("ops");}}).show();
    }
    private void history(){section("سجل عمليات الصرف");info("اضغط على أي عملية لتعديل الكمية أو حذفها. التعديلات محفوظة محليًا على هذا الجهاز.");Cursor c=db.history();if(c.getCount()==0){body.addView(txt("لا توجد عمليات مسجلة حتى الآن.",14,MUTED,false));}while(c.moveToNext()){int opId=c.getInt(0);LinearLayout item=col();item.setPadding(14,12,14,12);item.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,15));item.addView(txt(c.getString(1),15,INK,true));item.addView(txt(c.getInt(2)+" رغيف  •  "+c.getString(3),12,MUTED,false));item.setOnClickListener(new View.OnClickListener(){public void onClick(View v){operationDialog(opId);}});LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=8;body.addView(item,p);}c.close();TextView undo=btn("التراجع عن آخر عملية صرف",RED);body.addView(undo,lp(-1,-2));undo.setOnClickListener(new View.OnClickListener(){public void onClick(View v){int last=db.lastOperationId();if(last<1){toast("لا توجد عملية للتراجع عنها.");return;}new AlertDialog.Builder(MainActivity.this).setTitle("تأكيد التراجع").setMessage("سيتم حذف أحدث عملية صرف مسجلة محليًا. هل تريد المتابعة؟").setNegativeButton("إلغاء",null).setPositiveButton("تراجع",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){db.deleteOperation(last);toast("تم التراجع عن آخر عملية.");show("history");}}).show();}});TextView export=btn("تصدير السجل CSV",BLUE);LinearLayout.LayoutParams ep=lp(-1,-2);ep.topMargin=8;body.addView(export,ep);export.setOnClickListener(new View.OnClickListener(){public void onClick(View v){exportCsv();}});TextView pdf=btn("إنشاء تقرير PDF",NAVY);LinearLayout.LayoutParams pp=lp(-1,-2);pp.topMargin=8;body.addView(pdf,pp);pdf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){createPdf();}});}
    private void operationDialog(int id){Cursor c=db.operation(id);if(!c.moveToFirst()){c.close();return;}int qty0=c.getInt(1);String name=c.getString(2),date=c.getString(3);int cardId=c.getInt(4);c.close();EditText qty=field("الكمية بالأرغفة");qty.setInputType(2);qty.setText(String.valueOf(qty0));new AlertDialog.Builder(MainActivity.this).setTitle("عملية: "+name).setMessage("التاريخ: "+date).setView(qty).setNeutralButton("حذف",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){new AlertDialog.Builder(MainActivity.this).setMessage("تأكيد حذف العملية؟").setNegativeButton("إلغاء",null).setPositiveButton("حذف",new DialogInterface.OnClickListener(){public void onClick(DialogInterface x,int y){db.deleteOperation(id);show("history");}}).show();}}).setNegativeButton("إغلاق",null).setPositiveButton("حفظ التعديل",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{int q=Integer.parseInt(qty.getText().toString());if(q<1||(date.length()>=10&&date.substring(0,10).equals(db.today())&&q>db.remainingTodayExcept(cardId,id)+qty0))throw new Exception();db.updateOperation(id,q);toast("تم تعديل العملية.");show("history");}catch(Exception e){toast("أدخل كمية صحيحة.");}}}).show();}
    private void reports(){
        LinearLayout tabs=row();String[] names={"اليوم","الأسبوع","الشهر"};for(int i=0;i<3;i++){int k=i;TextView t=card(names[i],14,range==i?GOLD:paper(),range==i?0xFF172B4D:INK);cell(tabs,t);t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){range=k;show("reports");}});}put(tabs);
        int total=range==0?db.todayLoaves():range==1?db.weekLoaves():db.monthLoaves();
        String where=range==0?"substr(ops.created,1,10)=date('now','localtime')":range==1?"date(substr(ops.created,1,10))>=date('now','localtime','-6 day')":"substr(ops.created,1,7)=strftime('%Y-%m','now','localtime')";
        put(new Donut(total,where),lp(-1,170));
        Cursor q=db.getReadableDatabase().rawQuery("SELECT cards.name,SUM(ops.qty) FROM ops JOIN cards ON cards.id=ops.card_id WHERE "+where+" GROUP BY cards.id ORDER BY 2 DESC",null);
        int n=0;while(q.moveToNext()&&total>0){put(txt("●  "+q.getString(0)+"   "+Math.round(q.getInt(1)*100f/total)+"%",14,n<3?COLORS[n]:MUTED,true));n++;}q.close();TextView historyBtn=btn("◷  فتح سجل عمليات الصرف",NAVY);body.addView(historyBtn,lp(-1,-2));historyBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show("history");}});stat("عمليات اليوم",String.valueOf(db.todayCount()),"عدد عمليات الصرف اليوم");stat("أرغفة اليوم",db.todayLoaves()+" رغيف","إجمالي الكميات المسجلة");stat("عمليات آخر 7 أيام",String.valueOf(db.weekCount()),"الأسبوع الحالي المتحرك");stat("أرغفة آخر 7 أيام",db.weekLoaves()+" رغيف","إجمالي الكميات");stat("عمليات الشهر",String.valueOf(db.monthCount()),"من بداية الشهر");stat("أرغفة الشهر",db.monthLoaves()+" رغيف","إجمالي الكميات المسجلة");section("مقارنة آخر 7 أيام");body.addView(new WeeklyChart(),lp(-1,180));TextView exp=btn("تصدير كل العمليات CSV",BLUE);body.addView(exp,lp(-1,-2));exp.setOnClickListener(new View.OnClickListener(){public void onClick(View v){exportCsv();}});TextView pdf=btn("حفظ تقرير PDF",NAVY);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=8;body.addView(pdf,p);pdf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){createPdf();}});info("التقارير مبنية على البيانات المسجلة محليًا فقط، ولا تمثل كشفًا رسميًا من منظومة التموين.");}
    private class Donut extends View{int total;java.util.ArrayList<Integer> v=new java.util.ArrayList<Integer>();
        Donut(int t,String where){super(MainActivity.this);total=t;Cursor c=db.getReadableDatabase().rawQuery("SELECT SUM(ops.qty) FROM ops JOIN cards ON cards.id=ops.card_id WHERE "+where+" GROUP BY cards.id ORDER BY 1 DESC",null);while(c.moveToNext())v.add(c.getInt(0));c.close();}
        protected void onDraw(android.graphics.Canvas g){android.graphics.Paint p=new android.graphics.Paint(1);float x=getWidth()/2f,y=getHeight()/2f,r=y-dp(16);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(dp(22));p.setColor(0xFFD8E1F3);g.drawCircle(x,y,r,p);
            float at=-90;for(int i=0;i<v.size()&&total>0;i++){float sw=v.get(i)*360f/total;p.setColor(i<3?COLORS[i]:MUTED);g.drawArc(x-r,y-r,x+r,y+r,at,sw,false,p);at+=sw;}
            p.setStyle(android.graphics.Paint.Style.FILL);p.setTextAlign(android.graphics.Paint.Align.CENTER);p.setColor(darkMode?Color.WHITE:NAVY);p.setTextSize(dp(28));g.drawText(""+total,x,y+dp(4),p);p.setTextSize(dp(12));g.drawText("إجمالي الأرغفة",x,y+dp(24),p);}}
    private class WeeklyChart extends View{android.graphics.Paint paint=new android.graphics.Paint(3);WeeklyChart(){super(MainActivity.this);setBackground(shape(Color.WHITE,16));}protected void onDraw(android.graphics.Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();paint.setColor(MUTED);paint.setTextSize(26);c.drawText("الأرغفة المصروفة يوميًا",w-24,32,paint);int max=Math.max(1,db.weekMax());int[] vals=db.weekValues();String[] days={"6","5","4","3","2","1","اليوم"};int base=h-34;int bw=Math.max(18,(w-48)/10);for(int i=0;i<7;i++){int x=18+i*(bw+12);int bh=(int)((h-88)*(vals[i]/(float)max));paint.setColor(BLUE);c.drawRoundRect(x,base-bh,x+bw,base,10,10,paint);paint.setColor(MUTED);paint.setTextSize(20);c.drawText(days[i],x, h-8,paint);}}}
    private void settings(){section("الإعدادات");stat("FornCards","إدارة المخبز بسهولة","الإصدار 3.0 Professional");TextView theme=btn(darkMode?"التبديل إلى الوضع النهاري":"التبديل إلى الوضع الليلي",BLUE);body.addView(theme,lp(-1,-2));theme.setOnClickListener(new View.OnClickListener(){public void onClick(View v){darkMode=!darkMode;getPreferences(0).edit().putBoolean("dark",darkMode).apply();show("settings");}});TextView pin=btn(getPreferences(0).getBoolean("pin_enabled",false)?"تغيير أو إلغاء رمز PIN":"تفعيل قفل PIN",NAVY);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=8;body.addView(pin,p);pin.setOnClickListener(new View.OnClickListener(){public void onClick(View v){pinSettings();}});TextView backup=btn("إنشاء نسخة احتياطية JSON",GREEN);p=lp(-1,-2);p.topMargin=8;body.addView(backup,p);backup.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startBackup();}});TextView restore=btn("استعادة نسخة احتياطية JSON",BLUE);p=lp(-1,-2);p.topMargin=8;body.addView(restore,p);restore.setOnClickListener(new View.OnClickListener(){public void onClick(View v){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_RESTORE);}});TextView csv=btn("تصدير سجل العمليات CSV",NAVY);p=lp(-1,-2);p.topMargin=8;body.addView(csv,p);csv.setOnClickListener(new View.OnClickListener(){public void onClick(View v){exportCsv();}});TextView pdf=btn("إنشاء تقرير PDF",NAVY);p=lp(-1,-2);p.topMargin=8;body.addView(pdf,p);pdf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){createPdf();}});TextView importCards=btn("استيراد البطاقات من CSV (من Excel)",GREEN);p=lp(-1,-2);p.topMargin=8;body.addView(importCards,p);importCards.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startImportCards();}});TextView auditBtn=btn("سجل المراجعة والتعديلات",BLUE);p=lp(-1,-2);p.topMargin=8;body.addView(auditBtn,p);auditBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show("audit");}});TextView about=btn("حول التطبيق",NAVY);p=lp(-1,-2);p.topMargin=8;body.addView(about,p);about.setOnClickListener(new View.OnClickListener(){public void onClick(View v){new AlertDialog.Builder(MainActivity.this).setTitle("FornCards 3.0").setMessage("إدارة محلية لسجلات المخبز والبطاقات والعمليات. لا يتصل بمنظومة التموين الرسمية ولا يتحقق من صلاحية البطاقات أو ينفذ الصرف الحكومي.").setPositiveButton("حسنًا",null).show();}});}
    private void audit(){
        section("سجل المراجعة");
        info("يسجل هذا القسم الإضافات والتعديلات والحذف وعمليات الصرف والتراجع عنها على هذا الجهاز.");
        Cursor c=db.auditRows();
        if(c.getCount()==0) body.addView(txt("لا توجد تغييرات مسجلة بعد.",13,MUTED,false));
        while(c.moveToNext()){
            LinearLayout item=col();item.setPadding(dp(13),dp(11),dp(13),dp(11));
            item.setBackground(shape(darkMode?0xFF1B2A40:Color.WHITE,15));
            item.addView(txt(c.getString(1),14,INK,true));
            item.addView(txt(c.getString(2)+"  •  "+c.getString(3),11,MUTED,false));
            LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(7);body.addView(item,p);
        }
        c.close();
    }
    private void startImportCards(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"text/*","text/csv","application/vnd.ms-excel","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"});
        i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_IMPORT);
    }
    private String readUriText(Uri u)throws Exception{
        try(InputStream in=getContentResolver().openInputStream(u);ByteArrayOutputStream b=new ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)b.write(buf,0,n);
            return new String(b.toByteArray(),"UTF-8").replace(String.valueOf((char)0xFEFF),"");
        }
    }
    private void importCardsText(String raw){
        String[] lines=raw.split("\\r?\\n");int added=0,skipped=0;
        for(int i=1;i<lines.length;i++){
            String line=lines[i].trim();if(line.isEmpty())continue;
            List<String> cells=parseCsvLine(line);
            if(cells.size()<4){skipped++;continue;}
            try{
                String name=cells.get(0).trim(),number=cells.get(1).trim();
                int members=Integer.parseInt(cells.get(2).trim()),quota=Integer.parseInt(cells.get(3).trim());
                if(name.isEmpty()||members<1||quota<1||db.cardNumberExists(number)){skipped++;continue;}
                db.addCard(name,number,members,quota);added++;
            }catch(Exception ex){skipped++;}
        }
        db.audit("استيراد بطاقات","إضافة "+added+" بطاقة؛ تخطي "+skipped);
        new AlertDialog.Builder(MainActivity.this).setTitle("نتيجة الاستيراد")
            .setMessage("تمت إضافة "+added+" بطاقة.\\nتم تخطي "+skipped+" صف.")
            .setPositiveButton("حسنًا",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){show("cards");}}).show();
    }
    private List<String> parseCsvLine(String line){
        ArrayList<String> out=new ArrayList<>();StringBuilder cell=new StringBuilder();boolean quoted=false;
        for(int i=0;i<line.length();i++){char ch=line.charAt(i);
            if(ch=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){cell.append('"');i++;}else quoted=!quoted;}
            else if(ch==','&&!quoted){out.add(cell.toString());cell.setLength(0);}else cell.append(ch);
        }out.add(cell.toString());return out;
    }
    private void pinSettings(){EditText e=field("أدخل رمز PIN من 4 إلى 8 أرقام");e.setInputType(2);new AlertDialog.Builder(MainActivity.this).setTitle("إعداد قفل التطبيق").setMessage("اترك الحقل فارغًا لإلغاء القفل.").setView(e).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){String v=e.getText().toString();if(v.isEmpty()){getPreferences(0).edit().putBoolean("pin_enabled",false).remove("pin").apply();toast("تم إلغاء قفل PIN.");}else if(v.matches("[0-9]{4,8}")){getPreferences(0).edit().putBoolean("pin_enabled",true).putString("pin",pinHash(v)).apply();toast("تم تفعيل PIN.");}else toast("الرمز يجب أن يكون من 4 إلى 8 أرقام.");show("settings");}}).show();}
    private String pinHash(String value){try{java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");byte[] b=md.digest(value.getBytes("UTF-8"));StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02x",x));return s.toString();}catch(Exception e){return "";}}
    private void showPinUnlock(){
        LinearLayout x=col();x.setGravity(Gravity.CENTER);x.setBackgroundColor(NAVY);setContentView(x);
        x.addView(mid("🫓",64,Color.WHITE));TextView l=mid("",34,Color.WHITE);l.setText(logo());x.addView(l);x.addView(mid("أدخل رقم PIN",18,Color.WHITE));
        String dots="";for(int i=0;i<Math.max(4,pinTyped.length());i++)dots+=i<pinTyped.length()?"● ":"○ ";x.addView(mid(dots,28,GOLD));
        String[][] keys={{"1","2","3"},{"4","5","6"},{"7","8","9"},{"⌫","0","✓"}};
        for(String[] line:keys){LinearLayout r=row();r.setGravity(Gravity.CENTER);r.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            for(String k:line){TextView b=card(k,24,0xFF17408C,Color.WHITE);LinearLayout.LayoutParams p=lp(72,64);p.setMargins(dp(8),dp(6),dp(8),dp(6));r.addView(b,p);
                b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(k.equals("⌫")){if(pinTyped.length()>0)pinTyped=pinTyped.substring(0,pinTyped.length()-1);}else if(k.equals("✓")){if(pinHash(pinTyped).equals(getPreferences(0).getString("pin",""))){pinTyped="";show("home");return;}toast("رمز PIN غير صحيح.");pinTyped="";}else if(pinTyped.length()<8)pinTyped+=k;showPinUnlock();}});}
            x.addView(r);}
    }
    private void startBackup(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"FornCards-backup.json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_BACKUP);}
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;try{Uri u=data.getData();if(requestCode==REQ_BACKUP){try(OutputStream out=getContentResolver().openOutputStream(u)){out.write(db.backupJson().getBytes("UTF-8"));}toast("تم إنشاء النسخة الاحتياطية.");}else if(requestCode==REQ_RESTORE){StringBuilder dataText=new StringBuilder();try(InputStream in=getContentResolver().openInputStream(u)){ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)b.write(buf,0,n);dataText.append(new String(b.toByteArray(),"UTF-8"));}String backup=dataText.toString();new AlertDialog.Builder(MainActivity.this).setTitle("تأكيد الاستعادة").setMessage("سيتم استبدال البيانات الحالية بالنسخة المختارة. يُفضّل إنشاء نسخة احتياطية أولًا. هل تريد المتابعة؟").setNegativeButton("إلغاء",null).setPositiveButton("استعادة",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{db.restoreJson(backup);toast("تمت استعادة النسخة الاحتياطية.");show("home");}catch(Exception e){toast("تعذر الاستعادة: "+e.getMessage());}}}).show();}else if(requestCode==REQ_PDF){writePdf(u);toast("تم حفظ تقرير PDF.");}else if(requestCode==REQ_IMPORT){importCardsText(readUriText(u));}}catch(Exception e){toast("تعذر إكمال العملية: "+e.getMessage());}}
    private void writePdf(Uri uri)throws Exception{PdfDocument doc=new PdfDocument();PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(595,842,1).create();PdfDocument.Page page=doc.startPage(info);android.widget.TextView tv=new android.widget.TextView(this);tv.setText(pendingPdf);tv.setTextSize(16);tv.setTextColor(Color.BLACK);tv.setPadding(36,36,36,36);tv.setTextDirection(View.TEXT_DIRECTION_RTL);tv.setGravity(Gravity.RIGHT);tv.setBackgroundColor(Color.WHITE);tv.measure(View.MeasureSpec.makeMeasureSpec(523,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(770,View.MeasureSpec.AT_MOST));tv.layout(0,0,523,tv.getMeasuredHeight());page.getCanvas().save();page.getCanvas().translate(36,36);tv.draw(page.getCanvas());page.getCanvas().restore();doc.finishPage(page);try(OutputStream out=getContentResolver().openOutputStream(uri)){doc.writeTo(out);}finally{doc.close();}}
    private void cardReport(int id){Cursor c=db.card(id);if(!c.moveToFirst()){c.close();return;}String name=c.getString(1),num=c.getString(2);int quota=c.getInt(4),members=c.getInt(3);c.close();int today=db.cardToday(id),month=db.cardMonth(id);new AlertDialog.Builder(MainActivity.this).setTitle("تفاصيل البطاقة").setMessage("الاسم: "+name+"\nرقم البطاقة: "+(num.isEmpty()?"غير مسجل":num)+"\nالأفراد: "+members+"\nالحصة اليومية المسجلة: "+quota+"\nالمصروف اليوم: "+today+" رغيف\nالمتبقي وفق سجل اليوم: "+Math.max(0,quota-today)+" رغيف\nالمصروف هذا الشهر: "+month+" رغيف").setPositiveButton("إنشاء تقرير PDF",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){createCardPdf(id,name);}}).setNegativeButton("إغلاق",null).show();}
    private void createPdf(){pendingPdf=db.pdfText("تقرير FornCards");Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/pdf");i.putExtra(Intent.EXTRA_TITLE,"FornCards-report.pdf");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PDF);}
    private void createCardPdf(int id,String name){pendingPdf=db.cardPdfText(id,name);Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/pdf");i.putExtra(Intent.EXTRA_TITLE,"FornCards-card-report.pdf");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PDF);}
    private void exportCsv(){String csv=db.csv();Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/csv");i.putExtra(Intent.EXTRA_SUBJECT,"FornCards - سجل عمليات الصرف");i.putExtra(Intent.EXTRA_TEXT,csv);try{startActivity(Intent.createChooser(i,"تصدير أو مشاركة سجل CSV"));}catch(Exception e){toast("تعذر فتح خيارات المشاركة.");}}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    private class DB extends SQLiteOpenHelper {DB(){super(MainActivity.this,"forncards.db",null,3);}public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE cards(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,number TEXT,members INTEGER NOT NULL,quota INTEGER NOT NULL)");d.execSQL("CREATE TABLE ops(id INTEGER PRIMARY KEY AUTOINCREMENT,card_id INTEGER NOT NULL,qty INTEGER NOT NULL,created TEXT NOT NULL,FOREIGN KEY(card_id) REFERENCES cards(id))");d.execSQL("CREATE TABLE audit(id INTEGER PRIMARY KEY AUTOINCREMENT,action TEXT NOT NULL,details TEXT,created TEXT NOT NULL)");}public void onUpgrade(SQLiteDatabase d,int old,int now){if(old<2){try{d.execSQL("ALTER TABLE ops ADD COLUMN created_time TEXT");}catch(Exception ignored){}}if(old<3){d.execSQL("CREATE TABLE IF NOT EXISTS audit(id INTEGER PRIMARY KEY AUTOINCREMENT,action TEXT NOT NULL,details TEXT,created TEXT NOT NULL)");d.execSQL("INSERT INTO audit(action,details,created) VALUES('ترقية التطبيق','تم تحديث قاعدة البيانات مع الحفاظ على البيانات القديمة',datetime('now','localtime'))");}}
        String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}String month(){return new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());}
        void audit(String action,String details){ContentValues v=new ContentValues();v.put("action",action);v.put("details",details);v.put("created",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()));getWritableDatabase().insert("audit",null,v);}
        Cursor auditRows(){return getReadableDatabase().rawQuery("SELECT id,action,details,created FROM audit ORDER BY id DESC LIMIT 500",null);}
        boolean cardNumberExists(String number){if(number==null||number.trim().isEmpty())return false;return count("SELECT COUNT(*) FROM cards WHERE number=?",new String[]{number.trim()})>0;}
        void addCard(String n,String no,int m,int q){ContentValues v=new ContentValues();v.put("name",n);v.put("number",no);v.put("members",m);v.put("quota",q);getWritableDatabase().insertOrThrow("cards",null,v);audit("إضافة بطاقة",n+" • "+no);}
        void updateCard(int id,String n,String no,int m,int q){ContentValues v=new ContentValues();v.put("name",n);v.put("number",no);v.put("members",m);v.put("quota",q);getWritableDatabase().update("cards",v,"id=?",new String[]{""+id});audit("تعديل بطاقة",n+" • "+no);}
        void deleteCard(int id){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{d.delete("ops","card_id=?",new String[]{""+id});d.delete("cards","id=?",new String[]{""+id});ContentValues av=new ContentValues();av.put("action","حذف بطاقة");av.put("details","رقم داخلي "+id);av.put("created",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()));d.insert("audit",null,av);d.setTransactionSuccessful();}finally{d.endTransaction();}}
        Cursor cards(String term){String t="%"+term+"%";return getReadableDatabase().rawQuery("SELECT * FROM cards WHERE name LIKE ? OR number LIKE ? ORDER BY id DESC",new String[]{t,t});}
        Cursor card(int id){return getReadableDatabase().rawQuery("SELECT * FROM cards WHERE id=?",new String[]{""+id});}
        int remainingToday(int id){Cursor c=card(id);if(!c.moveToFirst()){c.close();return 0;}int quota=c.getInt(4);c.close();Cursor s=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(qty),0) FROM ops WHERE card_id=? AND substr(created,1,10)=?",new String[]{""+id,today()});s.moveToFirst();int used=s.getInt(0);s.close();return Math.max(0,quota-used);}
        void addOperation(int id,int q){ContentValues v=new ContentValues();v.put("card_id",id);v.put("qty",q);v.put("created",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()));getWritableDatabase().insertOrThrow("ops",null,v);audit("تسجيل صرف","بطاقة "+id+" • "+q+" رغيف");}
        int count(String sql,String[] args){Cursor c=getReadableDatabase().rawQuery(sql,args);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int countCards(){return count("SELECT COUNT(*) FROM cards",null);}int todayCount(){return count("SELECT COUNT(*) FROM ops WHERE substr(created,1,10)=?",new String[]{today()});}int todayLoaves(){return count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE substr(created,1,10)=?",new String[]{today()});}int monthCount(){return count("SELECT COUNT(*) FROM ops WHERE substr(created,1,7)=?",new String[]{month()});}int monthLoaves(){return count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE substr(created,1,7)=?",new String[]{month()});}
        Cursor history(){return getReadableDatabase().rawQuery("SELECT ops.id,cards.name,ops.qty,ops.created FROM ops LEFT JOIN cards ON cards.id=ops.card_id ORDER BY ops.id DESC LIMIT 500",null);}
        String csv(){StringBuilder b=new StringBuilder("operation_id,customer,card_number,loaves,date\n");Cursor c=getReadableDatabase().rawQuery("SELECT ops.id,cards.name,cards.number,ops.qty,ops.created FROM ops LEFT JOIN cards ON cards.id=ops.card_id ORDER BY ops.id DESC",null);while(c.moveToNext()){b.append(c.getInt(0)).append(',').append(quote(c.getString(1))).append(',').append(quote(c.getString(2))).append(',').append(c.getInt(3)).append(',').append(quote(c.getString(4))).append('\n');}c.close();return b.toString();}
        int lastOperationId(){Cursor c=getReadableDatabase().rawQuery("SELECT id FROM ops ORDER BY id DESC LIMIT 1",null);int id=c.moveToFirst()?c.getInt(0):0;c.close();return id;}
        Cursor operation(int id){return getReadableDatabase().rawQuery("SELECT ops.id,ops.qty,cards.name,ops.created,ops.card_id FROM ops LEFT JOIN cards ON cards.id=ops.card_id WHERE ops.id=?",new String[]{""+id});}
        void updateOperation(int id,int q){ContentValues v=new ContentValues();v.put("qty",q);getWritableDatabase().update("ops",v,"id=?",new String[]{""+id});audit("تعديل عملية صرف","عملية "+id+" • "+q+" رغيف");}
        void deleteOperation(int id){getWritableDatabase().delete("ops","id=?",new String[]{""+id});audit("حذف / تراجع عن صرف","رقم العملية "+id);}
        int remainingTodayExcept(int cardId,int opId){Cursor c=card(cardId);if(!c.moveToFirst()){c.close();return 0;}int quota=c.getInt(4);c.close();return Math.max(0,quota-count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE card_id=? AND substr(created,1,10)=? AND id<>?",new String[]{""+cardId,today(),""+opId}));}
        int cardToday(int id){return count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE card_id=? AND substr(created,1,10)=?",new String[]{""+id,today()});}
        int cardMonth(int id){return count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE card_id=? AND substr(created,1,7)=?",new String[]{""+id,month()});}
        int weekCount(){return count("SELECT COUNT(*) FROM ops WHERE date(substr(created,1,10))>=date('now','-6 day')",null);}int weekLoaves(){return count("SELECT COALESCE(SUM(qty),0) FROM ops WHERE date(substr(created,1,10))>=date('now','-6 day')",null);}
        int[] weekValues(){int[] a=new int[7];for(int i=0;i<7;i++){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(qty),0) FROM ops WHERE date(substr(created,1,10))=date('now',?)",new String[]{"-"+(6-i)+" day"});if(c.moveToFirst())a[i]=c.getInt(0);c.close();}return a;}int weekMax(){int m=0;for(int x:weekValues())m=Math.max(m,x);return m;}
        String backupJson(){try{JSONObject root=new JSONObject();root.put("app","FornCards");root.put("schema",1);JSONArray ca=new JSONArray();Cursor c=getReadableDatabase().rawQuery("SELECT id,name,number,members,quota FROM cards",null);while(c.moveToNext()){JSONObject o=new JSONObject();o.put("id",c.getInt(0));o.put("name",c.getString(1));o.put("number",c.getString(2));o.put("members",c.getInt(3));o.put("quota",c.getInt(4));ca.put(o);}c.close();JSONArray ops=new JSONArray();c=getReadableDatabase().rawQuery("SELECT id,card_id,qty,created FROM ops",null);while(c.moveToNext()){JSONObject o=new JSONObject();o.put("id",c.getInt(0));o.put("card_id",c.getInt(1));o.put("qty",c.getInt(2));o.put("created",c.getString(3));ops.put(o);}c.close();root.put("cards",ca);root.put("operations",ops);return root.toString(2);}catch(Exception e){throw new RuntimeException(e);}}
        void restoreJson(String json)throws Exception{JSONObject root=new JSONObject(json);if(!"FornCards".equals(root.optString("app"))||root.optInt("schema",0)!=1)throw new Exception("صيغة النسخة غير مدعومة");JSONArray ca=root.getJSONArray("cards"),ops=root.getJSONArray("operations");if(ca.length()>100000||ops.length()>1000000)throw new Exception("حجم النسخة أكبر من المسموح");SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{d.delete("ops",null,null);d.delete("cards",null,null);HashSet<Integer> ids=new HashSet<>();for(int i=0;i<ca.length();i++){JSONObject o=ca.getJSONObject(i);int id=o.getInt("id"),m=o.getInt("members"),q=o.getInt("quota");String n=o.getString("name");if(id<1||m<1||q<1||n.trim().isEmpty()||ids.contains(id))throw new Exception("بيانات بطاقة غير صحيحة");ids.add(id);ContentValues v=new ContentValues();v.put("id",id);v.put("name",n);v.put("number",o.optString("number",""));v.put("members",m);v.put("quota",q);d.insertOrThrow("cards",null,v);}for(int i=0;i<ops.length();i++){JSONObject o=ops.getJSONObject(i);int id=o.getInt("id"),card=o.getInt("card_id"),q=o.getInt("qty");String date=o.getString("created");if(id<1||!ids.contains(card)||q<1||date.length()<10)throw new Exception("بيانات عملية غير صحيحة");ContentValues v=new ContentValues();v.put("id",id);v.put("card_id",card);v.put("qty",q);v.put("created",date);d.insertOrThrow("ops",null,v);}d.setTransactionSuccessful();}finally{d.endTransaction();}}
        String pdfText(String title){StringBuilder b=new StringBuilder(title+"\nتاريخ الإنشاء: "+new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date())+"\n\nالبطاقات: "+countCards()+"\nعمليات اليوم: "+todayCount()+"\nأرغفة اليوم: "+todayLoaves()+"\nعمليات الأسبوع: "+weekCount()+"\nأرغفة الأسبوع: "+weekLoaves()+"\nعمليات الشهر: "+monthCount()+"\nأرغفة الشهر: "+monthLoaves()+"\n\nتنبيه: تقرير محلي غير رسمي ولا يمثل بيانات منظومة التموين.");return b.toString();}
        String cardPdfText(int id,String name){return "تقرير البطاقة: "+name+"\nتاريخ الإنشاء: "+new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date())+"\nإجمالي اليوم: "+cardToday(id)+" رغيف\nإجمالي الشهر: "+cardMonth(id)+" رغيف\n\nتقرير محلي غير رسمي.";}
        String quote(String s){if(s==null)return"\"\"";return"\""+s.replace("\"","\"\"")+"\"";}
    }
}
