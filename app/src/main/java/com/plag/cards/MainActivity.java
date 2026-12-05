package com.plag.cards;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private final List<Card> cards=new ArrayList<>();
    private LinearLayout container;
    private TextView count;
    private EditText search;
    private GmsBarcodeScanner scanner;
    private String pendingImage="";
    private TextView imageStatus;
    private static final int PICK_IMAGE=31;
    private int dp(float v){return UI.dp(this,v);}
    private TextView text(String s,int size,int color,boolean bold){return UI.text(this,s,size,color,bold);}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private TextView action(String label,int color,int bg){TextView t=text(label,15,color,true);t.setGravity(Gravity.CENTER);t.setBackground(UI.bg(this,bg,16));t.setMinHeight(dp(48));return t;}
    private void space(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(n)));}
    @Override public void onCreate(Bundle state){super.onCreate(state);scanner=GmsBarcodeScanning.getClient(this);cards.addAll(CardStorage.load(this));
        LinearLayout root=vertical();root.setBackgroundColor(UI.BG);UI.insets(this,root,20,14,20,12);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon=new ImageView(this);icon.setImageResource(R.mipmap.ic_launcher);brand.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));
        TextView word=text("  ПЛАГ / КАРТЫ",12,UI.MUTED,true);brand.addView(word,new LinearLayout.LayoutParams(0,-2,1));
        TextView help=action("?",UI.INK,0xffe7eaf3);help.setContentDescription("Как настроить виджет");brand.addView(help,new LinearLayout.LayoutParams(dp(42),dp(42)));help.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Карты на главном экране").setMessage("Удерживайте пустое место на домашнем экране Android → Виджеты → Плаг Карты. Виджет 2 × 1 показывает первые две карты. Нажмите на ⋯ у карты и выберите «В начало / в виджет», чтобы изменить порядок.").setPositiveButton("Понятно",null).show());root.addView(brand);
        space(root,14);root.addView(text("Мои карты",34,UI.INK,true));count=text("",14,UI.MUTED,false);root.addView(count);space(root,16);
        search=new EditText(this);search.setSingleLine(true);search.setTextSize(15);search.setHint("Поиск магазина");search.setTextColor(UI.INK);search.setHintTextColor(UI.MUTED);search.setPadding(dp(16),0,dp(16),0);search.setBackground(UI.bg(this,UI.WHITE,16));root.addView(search,new LinearLayout.LayoutParams(-1,dp(50)));
        space(root,18);LinearLayout section=new LinearLayout(this);section.setGravity(Gravity.CENTER_VERTICAL);section.addView(text("Кошелёк",19,UI.INK,true),new LinearLayout.LayoutParams(0,-2,1));section.addView(text("Первые 2 — в виджете",11,UI.MUTED,false));root.addView(section);space(root,10);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);container=vertical();scroll.addView(container);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView add=action("＋  Добавить карту",UI.WHITE,UI.INK);root.addView(add,new LinearLayout.LayoutParams(-1,dp(56)));add.setOnClickListener(v->showEditor(null));
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int b,int c){render();} public void afterTextChanged(Editable e){}});
        setContentView(root);render();if(state==null && getIntent().getBooleanExtra("add_card",false))showEditor(null);
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(intent.getBooleanExtra("add_card",false))showEditor(null);}
    private void render(){count.setText(cards.size()+" • карты лояльности под рукой");container.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);List<Card> visible=new ArrayList<>();for(Card c:cards)if(c.name.toLowerCase(Locale.ROOT).contains(q)||c.code.contains(q))visible.add(c);
        if(visible.isEmpty()){LinearLayout empty=vertical();empty.setGravity(Gravity.CENTER);empty.setPadding(dp(18),dp(36),dp(18),dp(24));ImageView art=new ImageView(this);art.setImageBitmap(CardArt.render(this,null,640,376,false));empty.addView(art,new LinearLayout.LayoutParams(dp(190),dp(112)));space(empty,16);TextView title=text(cards.isEmpty()?"Начните с первой карты":"Ничего не найдено",20,UI.INK,true);title.setGravity(Gravity.CENTER);empty.addView(title);space(empty,8);TextView sub=text(cards.isEmpty()?"Сканируйте штрихкод или введите номер вручную.":"Попробуйте другое название.",14,UI.MUTED,false);sub.setGravity(Gravity.CENTER);empty.addView(sub);if(cards.isEmpty())empty.setOnClickListener(v->showEditor(null));container.addView(empty);return;}
        for(int i=0;i<visible.size();i+=2){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.TOP);for(int j=0;j<2;j++){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(j==0?0:dp(6),0,j==0?dp(6):0,dp(14));if(i+j<visible.size())row.addView(tile(visible.get(i+j)),lp);else row.addView(new View(this),lp);}container.addView(row);}
    }
    private View tile(Card c){LinearLayout tile=vertical();tile.setPadding(dp(5),dp(5),dp(5),dp(5));tile.setBackground(UI.bg(this,UI.WHITE,20));ImageView image=new ImageView(this);image.setImageBitmap(CardArt.render(this,c,640,376,false));image.setAdjustViewBounds(true);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setContentDescription(c.name+", открыть штрихкод");tile.addView(image,new LinearLayout.LayoutParams(-1,-2));image.setOnClickListener(v->open(c));image.setOnLongClickListener(v->{menu(c);return true;});LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER_VERTICAL);bottom.setPadding(dp(7),0,0,0);String tail=c.code.length()>4?c.code.substring(c.code.length()-4):c.code;TextView caption=text((cards.indexOf(c)<2?"★  ":"")+"•• "+tail,12,UI.MUTED,false);caption.setSingleLine();bottom.addView(caption,new LinearLayout.LayoutParams(0,dp(40),1));caption.setGravity(Gravity.CENTER_VERTICAL);caption.setOnClickListener(v->open(c));TextView more=text("⋯",25,UI.INK,true);more.setGravity(Gravity.CENTER);more.setContentDescription("Действия: "+c.name);bottom.addView(more,new LinearLayout.LayoutParams(dp(42),dp(44)));more.setOnClickListener(v->menu(c));tile.addView(bottom);return tile;}
    private void menu(Card c){new AlertDialog.Builder(this).setTitle(c.name).setItems(new String[]{"Открыть штрихкод","Изменить","В начало / в виджет","Удалить"},(d,w)->{if(w==0)open(c);if(w==1)showEditor(c);if(w==2){cards.remove(c);cards.add(0,c);save();Toast.makeText(this,"Карта теперь первая в виджете",Toast.LENGTH_SHORT).show();}if(w==3)new AlertDialog.Builder(this).setTitle("Удалить карту?").setMessage(c.name).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(a,b)->{cards.remove(c);save();}).show();}).show();}
    private void save(){CardStorage.save(this,cards);render();}
    private void open(Card c){startActivity(new Intent(this,CardDisplayActivity.class).putExtra("card_id",c.id));}
    private void showEditor(Card old){LinearLayout form=vertical();form.setPadding(dp(22),dp(6),dp(22),dp(10));EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Название магазина");EditText code=new EditText(this);code.setSingleLine(true);code.setHint("Номер или штрихкод");code.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);form.addView(name);form.addView(code);String[] formats={"CODE_128","EAN_13","EAN_8","QR_CODE","UPC_A","UPC_E","CODE_39","CODE_93","ITF","CODABAR","DATA_MATRIX","PDF_417","AZTEC"};Spinner format=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,formats);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);format.setAdapter(adapter);form.addView(format,new LinearLayout.LayoutParams(-1,dp(48)));pendingImage=old==null?"":old.image;if(old!=null){name.setText(old.name);code.setText(old.code);int f=Arrays.asList(formats).indexOf(old.format);format.setSelection(Math.max(0,f));}
        TextView scan=action("Сканировать камерой",UI.BLUE,0xffedf0fb);form.addView(scan);scan.setOnClickListener(v->scanner.startScan().addOnSuccessListener(barcode->{if(barcode.getRawValue()!=null){code.setText(barcode.getRawValue());code.setSelection(code.length());int f=Arrays.asList(formats).indexOf(BarcodeUtils.formatName(barcode.getFormat()));format.setSelection(Math.max(f,0));}}).addOnFailureListener(e->code.setError("Не удалось сканировать")));space(form,10);
        imageStatus=action(pendingImage.isEmpty()?"＋  Выбрать изображение":"✓  Изображение выбрано",UI.BLUE,0xffedf0fb);form.addView(imageStatus);imageStatus.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.setType("image/*");pick.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(pick,PICK_IMAGE);});TextView reset=text("Использовать стандартную иллюстрацию",13,UI.MUTED,false);reset.setPadding(0,dp(12),0,dp(8));reset.setOnClickListener(v->{pendingImage="";imageStatus.setText("＋  Выбрать изображение");});form.addView(reset);
        ScrollView scroll=new ScrollView(this);scroll.addView(form);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(old==null?"Новая карта":"Изменить карту").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{String n=name.getText().toString().trim(),value=code.getText().toString().trim(),f=(String)format.getSelectedItem();if(n.isEmpty()){name.setError("Введите название");return;}if(value.isEmpty()){code.setError("Введите код");return;}Bitmap test=BarcodeUtils.createBitmap(value,f,500,240);boolean valid=test.getWidth()>1;test.recycle();if(!valid){code.setError("Код не подходит для выбранного формата");return;}Card card=old==null?new Card(UUID.randomUUID().toString(),n,value,f):old;card.name=n;card.code=value;card.format=f;card.image=pendingImage;if(old==null)cards.add(card);save();dialog.dismiss();}));dialog.setOnDismissListener(d->imageStatus=null);dialog.show();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=PICK_IMAGE||result!=RESULT_OK||data==null||data.getData()==null||imageStatus==null)return;Uri uri=data.getData();try{BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}opts.inSampleSize=1;while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>1200)opts.inSampleSize*=2;opts.inJustDecodeBounds=false;Bitmap bitmap;try(InputStream in=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,opts);}if(bitmap==null)throw new IOException();String file="card_"+UUID.randomUUID()+".jpg";try(FileOutputStream out=openFileOutput(file,MODE_PRIVATE)){bitmap.compress(Bitmap.CompressFormat.JPEG,90,out);}bitmap.recycle();pendingImage=file;imageStatus.setText("✓  Изображение выбрано");}catch(Exception e){Toast.makeText(this,"Не удалось открыть изображение",Toast.LENGTH_SHORT).show();}}
}
