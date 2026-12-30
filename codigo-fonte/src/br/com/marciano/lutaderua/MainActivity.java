package br.com.marciano.lutaderua;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.net.Uri;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;
import java.util.*;
// Luta de Rua Acessível - jogo de luta um contra um viajando o mundo, criado por Marciano dos Santos.
// Lutadores e nomes originais. Adversário em estéreo, narrador curto, sons reais.
public class MainActivity extends Activity implements TextToSpeech.OnInitListener{
 static final String NOME="Luta de Rua Acessível";
 TextToSpeech tts;Handler h=new Handler(Looper.getMainLooper());Random rnd=new Random();
 SoundPool pool;HashMap<String,Integer> sons=new HashMap<>();MediaPlayer torcidaFundo;
 SharedPreferences prefs;Vibrator vibrador;TextView info,status;ArenaView arena;
 // lutadores do jogador: nome, estilo, especial, som do especial, força, velocidade, vida
 String[][] lutadores={
  {"Zé Capoeira","do Brasil, capoeira com ginga e chute giratório","Meia-lua Giratória","vento","8","9","100"},
  {"Kenji","do Japão, karatê firme e bola de energia nas mãos","Bola de Energia","raio","8","8","100"},
  {"Mei","da China, chute rápido que nem enxerga","Chuva de Chutes","vento","7","10","92"},
  {"Boris","da Rússia, grandalhão do agarrão que joga no chão","Abraço de Urso","forca","10","5","125"},
  {"Ravi","da Índia, braço longo e fogo pela boca","Língua de Fogo","fogo","8","7","98"},
  {"Jack","dos Estados Unidos, boxeador de soco pesado","Direto Relâmpago","soco2","9","7","105"},
  {"Nok","da Tailândia, muay thai de joelho e cotovelo","Joelhada Voadora","impacto","9","8","102"},
  {"Diego","da Espanha, toureiro veloz que desvia e investe","Investida do Touro","vento","7","10","94"}};
 // adversários do campeonato: nome, estilo, som do especial, vida, dano, rapidez (ms), defesa %, agressividade %
 String[][] adversarios={
  {"Pedrinho do Beco","brigão de rua, lento mas teimoso","forca","85","6","1500","10","45","Brasil","rua de Maceió, com feira ao fundo"},
  {"Lúcia Ginga","capoeirista rápida nos chutes giratórios","vento","90","7","1350","15","55","Brasil","praia de Pajuçara"},
  {"Tomás Touro","investida forte e pouca defesa","forca","105","8","1400","15","60","Espanha","praça de touros em Madri"},
  {"Mei-Lin","chutes rápidos em sequência","vento","95","8","1250","25","62","China","rua movimentada de Xangai"},
  {"Ivan Martelo","agarrão pesado que derruba","forca","125","9","1350","25","58","Rússia","porto gelado de São Petersburgo"},
  {"Arjun Fogo","cospe fogo de longe","fogo","110","10","1200","30","65","Índia","templo em Nova Délhi"},
  {"Mike Punho","boxeador de soco em sequência","soco2","115","10","1150","30","70","Estados Unidos","rua de Nova York"},
  {"Somsak Joelho","muay thai de joelhada dura","impacto","120","11","1100","35","70","Tailândia","mercado flutuante em Bangkok"},
  {"Yuki Vento","karatê rápido e bola de energia","raio","120","11","1050","40","72","Japão","templo em Tóquio"},
  {"Capitão Brasa","fogo forte e agressivo","fogo","130","12","1020","40","78","Portugal","porto de Lisboa"},
  {"Rainha do Gelo","rápida, defende e contra-ataca","vento","130","12","980","48","74","Canadá","rua nevada de Toronto"},
  {"Urso da Montanha","força bruta e muita vida","forca","160","13","1000","40","70","Rússia","montanha nos Urais"},
  {"Falcão do Deserto","voa em cima sem parar","vento","135","13","900","45","82","Egito","feira no Cairo, perto das pirâmides"},
  {"Dona Tempestade","energia e vento em sequência","raio","145","14","920","48","80","Jamaica","praia em Kingston"},
  {"Mestre Ferro","defende quase tudo e contra-ataca","impacto","155","14","900","56","76","Alemanha","rua antiga de Berlim"},
  {"Viúva da Névoa","some e ataca de surpresa","vento","145","14","870","52","82","Inglaterra","rua com névoa em Londres"},
  {"Trovão Negro","energia rápida que não avisa","raio","155","15","880","50","84","Nigéria","mercado em Lagos"},
  {"Rainha do Furacão","vento que empurra e derruba","vento","155","15","860","54","84","México","praça na Cidade do México"},
  {"General do Gelo Eterno","defesa forte e golpe pesado","forca","170","16","850","58","85","Noruega","porto gelado de Oslo"},
  {"Coronel Tempestade","o chefão final, forte, rápido e esperto, dono do torneio mundial","raio","195","17","800","60","88","base secreta","base secreta do Coronel, com torcida do mundo todo"}};
 int lutador=0,adversario=0,vitoriasCamp=0,geracaoEntre=0;boolean campeonato=true,manterCamp=false,lutando=false,pausado=false,roundAtivo=false,aguardandoFinal=false,entreLutas=false;
 int vidaJog=100,vidaJogMax=100,vidaAdv=100,vidaAdvMax=100,energia=30,distancia=3,roundsJog=0,roundsAdv=0,round=1,tempo=60;
 float ladoAdv=0.7f;long ultimoGolpe=0,defesaAte=0,congeladoAte=0;int marcoJog=100,marcoAdv=100;String ataquePendente=null;
 public void onCreate(Bundle b){super.onCreate(b);
  prefs=getSharedPreferences("lutaderua",MODE_PRIVATE);lutador=prefs.getInt("lutador",0);
  vibrador=(Vibrator)getSystemService(VIBRATOR_SERVICE);
  pool=new SoundPool.Builder().setMaxStreams(8).setAudioAttributes(new AudioAttributes.Builder()
   .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
  String[] nomes={"soco","soco2","chute","erro_ar","defesa","pulo","queda","grito","gongo","torcida","fogo","raio","vento","forca","impacto","passos","dano","aplausos","derrota","vitoria"};
  for(String n:nomes){int id=getResources().getIdentifier(n,"raw",getPackageName());if(id!=0)sons.put(n,pool.load(this,id,1));}
  tts=new TextToSpeech(this,this);menu();}
 public void onInit(int s){if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("pt","BR"));tts.setSpeechRate(1.25f);
  falar("Bem-vindo ao "+NOME+"! Luta um contra um viajando o mundo, só pelo ouvido. "+(temSalvo()?"Campeonato mundial salvo com "+lutadores[Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)))][0]+": adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0]+", no país "+adversarios[adversarioSalvo()][8]+". Aperte Continuar campeonato para retomar.":"Campeonato mundial com "+adversarios.length+" adversários em vários países. Aperte Jogar campeonato para começar."));}}
 int progresso(){return Math.max(0,Math.min(adversarios.length-1,prefs.getInt("progresso",0)));}
 int adversarioSalvo(){return Math.max(0,Math.min(adversarios.length-1,prefs.getInt("camp_adversario",progresso())));}
 boolean temSalvo(){return prefs.getBoolean("camp_salvo",false)||progresso()>0;}
 int vitoriasSalvas(){return prefs.getInt("camp_vitorias",adversarioSalvo());}
 void salvarCampeonato(boolean anunciar){
  int adv=campeonato?adversario:adversarioSalvo();
  int vit=campeonato?vitoriasCamp:vitoriasSalvas();
  int lut=campeonato?lutador:prefs.getInt("camp_lutador",lutador);
  prefs.edit().putBoolean("camp_salvo",true).putInt("camp_lutador",lut)
   .putInt("camp_adversario",adv).putInt("camp_vitorias",vit).putInt("progresso",adv).apply();
  if(anunciar)falar("Campeonato mundial salvo! Lutador "+lutadores[lut][0]+", adversário "+(adv+1)+" de "+adversarios.length+
   ", "+adversarios[adv][0]+", no país "+adversarios[adv][8]+", "+vit+" vitórias. Pode fechar o aplicativo e depois apertar Continuar campeonato.");}
 void falar(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"m");}
 void falarDepois(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_ADD,null,"m");}
 void vibrar(long ms){try{if(vibrador!=null)vibrador.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}catch(Exception e){}}
 void tocar(String nome,float pan,float vol){Integer id=sons.get(nome);if(id==null||pool==null)return;
  float e=vol*(pan<0?1f:1f-pan*0.75f),d=vol*(pan>0?1f:1f+pan*0.75f);
  pool.play(id,Math.max(0.05f,e),Math.max(0.05f,d),1,0,1f);}
 void tocar(String nome){tocar(nome,0f,1f);}
 LinearLayout tela(String titulo){ScrollView sv=new ScrollView(this);LinearLayout l=new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);l.setPadding(30,30,30,30);l.setBackgroundColor(Color.rgb(10,24,48));
  TextView t=new TextView(this);t.setText(titulo);t.setTextSize(34);t.setTextColor(Color.rgb(255,190,40));
  t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);t.setContentDescription(titulo);l.addView(t);
  info=new TextView(this);info.setTextSize(22);info.setTextColor(Color.WHITE);info.setGravity(Gravity.CENTER);
  info.setPadding(0,20,0,20);l.addView(info);sv.addView(l);setContentView(sv);return l;}
 Button botao(LinearLayout l,String texto,View.OnClickListener c){Button b=new Button(this);b.setText(texto);
  b.setTextSize(26);b.setMinHeight(140);b.setContentDescription(texto);b.setOnClickListener(c);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,12,0,12);b.setLayoutParams(p);l.addView(b);return b;}
 void pararTudo(){lutando=false;roundAtivo=false;entreLutas=false;geracaoEntre++;h.removeCallbacksAndMessages(null);
  if(torcidaFundo!=null){try{torcidaFundo.stop();torcidaFundo.release();}catch(Exception e){}torcidaFundo=null;}}
 void menu(){pararTudo();LinearLayout l=tela(NOME);
  arena=new ArenaView(this);arena.setContentDescription("Desenho de uma rua com dois lutadores frente a frente e torcida atrás.");
  float dens=getResources().getDisplayMetrics().density;
  l.addView(arena,new LinearLayout.LayoutParams(-1,(int)(240*dens)));
  info.setText("Luta um contra um viajando o mundo, só pelo ouvido. Seu lutador: "+lutadores[lutador][0]+", "+lutadores[lutador][1]+".\n"+
   (temSalvo()?"Campeonato mundial salvo com "+lutadores[Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)))][0]+": adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0]+", "+vitoriasSalvas()+" vitórias."
              :"Campeonato mundial com "+adversarios.length+" adversários em vários países, um atrás do outro até você perder ou virar campeão do mundo."));
  if(temSalvo())botao(l,"Continuar campeonato, adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0],v->continuarCampeonato());
  botao(l,"Jogar campeonato mundial, "+adversarios.length+" adversários em vários países",v->escolherLutador(true));
  if(temSalvo())botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Luta rápida separada, não mexe no campeonato",v->escolherLutador(false));
  botao(l,"Como jogar",v->comoJogar());
  botao(l,"Sobre o criador",v->sobre());}
 void escolherLutador(boolean camp){escolherLutador(camp,false);}
 void escolherLutador(boolean camp,boolean manter){campeonato=camp;manterCamp=manter;pararTudo();LinearLayout l=tela("Escolha seu lutador");
  info.setText(camp?(manter?"Trocar de lutador no campeonato, continuando contra "+adversarios[adversario][0]+", adversário "+(adversario+1)+" de "+adversarios.length+"."
                    :"Campeonato mundial: "+adversarios.length+" adversários em vários países, anunciando o próximo adversário e o país a cada vitória, até você perder ou derrotar o Coronel Tempestade e virar campeão do mundo.")
                    :"Luta rápida separada, contra adversário sorteado. Não avança, não altera e não mistura com o campeonato salvo.");
  falar("Escolha seu lutador. São "+lutadores.length+" lutadores.");
  for(int i=0;i<lutadores.length;i++){final int ii=i;String[] f=lutadores[i];
   botao(l,f[0]+", "+f[1]+". Especial: "+f[2]+". Força "+f[4]+", velocidade "+f[5]+", vida "+f[6]+".",
    v->{lutador=ii;prefs.edit().putInt("lutador",ii).apply();
     if(campeonato&&!manterCamp){adversario=0;vitoriasCamp=0;salvarCampeonato(false);}
     iniciarLuta();});}
  botao(l,"Voltar ao menu",v->menu());}
 void comoJogar(){pararTudo();LinearLayout l=tela("Como jogar");
  String texto="Use fones de ouvido. O adversário fica em estéreo: se você ouve os passos e a respiração dele na direita, ele está na direita. "
   +"A distância importa: soco só acerta de perto, chute acerta um pouco mais longe, e o especial alcança de longe. Se estiver longe, o narrador avisa e você aperta Avançar. "
   +"Botões da luta: Soco, Chute, Pular, que pula e chuta no ar, Abaixar e rasteira, que derruba de perto, Defender, Especial, Avançar, Recuar e Vida, que anuncia o placar. Um dedo de cada vez. "
   +"Quando ouvir o adversário gritar e preparar o golpe, aperte Defender rápido para apanhar bem menos. "
   +"Acertar golpes enche sua energia. Com energia pela metade ou mais, o Especial fica liberado. "
   +"Cada round dura 60 segundos. Quem zerar a vida do outro, ou tiver mais vida no fim do tempo, ganha o round. Quem ganhar dois rounds ganha a luta. "
      +"No campeonato mundial são "+adversarios.length+" adversários em vários países, cada vez mais fortes, até o Coronel Tempestade. Venceu uma luta, vitória limpa com torcida, o jogo anuncia o próximo adversário e o próximo país e já segue para a próxima luta, sucessivamente, até você perder. "
   +"O botão Salvar campeonato guarda seu lutador, o adversário atual e suas vitórias. Depois, mesmo fechando o aplicativo, o botão Continuar campeonato no menu retoma de onde você parou. "
   +"A luta rápida é separada: é só uma partida sorteada e não mexe no campeonato salvo. Boa luta, campeão!";
  info.setText(texto);falar(texto);
  botao(l,"Jogar campeonato mundial",v->escolherLutador(true));
  botao(l,"Voltar ao menu",v->menu());}
 void sobre(){pararTudo();LinearLayout l=tela("Sobre o criador");
  info.setText(NOME+", criado por Marciano dos Santos, natural de Maceió, Alagoas. Professor, pessoa com deficiência visual, "
   +"pai de Evelyn, Lucas e Eloá. Formado em Análise de Sistemas e em Serviço Social, pós-graduado em Docência da Educação "
   +"e especialista em acessibilidade.");
  falar(info.getText().toString());
  botao(l,"Falar com Marciano no WhatsApp, (82) 99655-0478",
   v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/5582996550478"))));
  botao(l,"Voltar",v->menu());}
 void iniciarLuta(){pararTudo();
  if(!campeonato)adversario=rnd.nextInt(adversarios.length);
  // no campeonato, adversario já vem do novo campeonato, da troca de lutador ou do salvo
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  if(campeonato)falar("Campeonato mundial, luta "+(adversario+1)+" de "+adversarios.length+", no país "+adversarios[adversario][8]+", cenário: "+adversarios[adversario][9]+". "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  else falar("Luta rápida separada, não mexe no campeonato. "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3800);}
 void continuarCampeonato(){pararTudo();campeonato=true;manterCamp=true;
  lutador=Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)));
  adversario=adversarioSalvo();vitoriasCamp=vitoriasSalvas();
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  falar("Continuando o campeonato mundial de onde você parou. "+vitoriasCamp+" vitórias. Luta "+(adversario+1)+" de "+adversarios.length+", no país "+adversarios[adversario][8]+", cenário: "+adversarios[adversario][9]+": "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3200);}
 void telaLuta(){LinearLayout l=tela(lutadores[lutador][0]+" contra "+adversarios[adversario][0]);
  info.setText(campeonato?"Campeonato mundial, luta "+(adversario+1)+" de "+adversarios.length+", país "+adversarios[adversario][8]+" ("+adversarios[adversario][9]+"). Vitórias: "+vitoriasCamp+"."
                          :"Luta rápida separada. Não altera o campeonato salvo.");
  arena=new ArenaView(this);arena.setContentDescription("Desenho da rua de luta com os dois lutadores frente a frente.");
  float dens=getResources().getDisplayMetrics().density;
  l.addView(arena,new LinearLayout.LayoutParams(-1,(int)(200*dens)));
  status=new TextView(this);status.setTextSize(26);status.setTextColor(Color.rgb(255,220,90));
  status.setGravity(Gravity.CENTER);status.setPadding(0,10,0,10);l.addView(status);
  String[][] botoes={{"Soco","soco"},{"Chute","chute"},{"Pular","pular"},{"Abaixar, rasteira","rasteira"},{"Defender","defender"},
   {"Especial, "+lutadores[lutador][2],"especial"},{"Avançar","avancar"},{"Recuar","recuar"},{"Vida, ouvir placar","vida"}};
  for(int i=0;i<botoes.length;i+=2){LinearLayout linha=new LinearLayout(this);linha.setOrientation(LinearLayout.HORIZONTAL);
   for(int j=i;j<Math.min(i+2,botoes.length);j++){final String acao=botoes[j][1];
    Button b=new Button(this);b.setText(botoes[j][0]);b.setTextSize(24);b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setTextColor(Color.WHITE);b.setBackgroundColor(j%2==0?Color.rgb(170,30,30):Color.rgb(40,60,150));
    b.setMinHeight((int)(150*dens));b.setContentDescription(botoes[j][0]);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(6,10,6,10);b.setLayoutParams(p);
    b.setOnClickListener(v->acao(acao));linha.addView(b);}
   l.addView(linha);}
  botao(l,"Pausar ou continuar",v->{pausado=!pausado;falar(pausado?"Pausado.":"Valendo!");});
  if(campeonato)botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Sair para o menu",v->menu());}
 void novoRound(){vidaJogMax=Integer.parseInt(lutadores[lutador][6]);vidaJog=vidaJogMax;
  vidaAdvMax=Integer.parseInt(adversarios[adversario][3]);vidaAdv=vidaAdvMax;
  energia=Math.max(energia,30);distancia=3;tempo=60;marcoJog=100;marcoAdv=100;ataquePendente=null;
  ladoAdv=rnd.nextBoolean()?0.7f:-0.7f;pausado=false;lutando=true;roundAtivo=false;
  atualizarStatus();if(arena!=null)arena.invalidate();
  tocar("torcida",0,0.8f);
  falar("Round "+round+". "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+". Prepare-se!");
  h.postDelayed(()->{if(!lutando)return;tocar("gongo");falar("Lutem!");roundAtivo=true;
   iniciarTorcida();h.postDelayed(this::tiqueTempo,1000);agendarAdversario();},2600);}
 void iniciarTorcida(){try{if(torcidaFundo!=null)return;
   torcidaFundo=MediaPlayer.create(this,R.raw.torcida);torcidaFundo.setLooping(true);
   torcidaFundo.setVolume(0.12f,0.12f);torcidaFundo.start();}catch(Exception e){}}
 String placar(){return "Round "+round+". Você "+vidaJog+" de vida, "+adversarios[adversario][0]+" "+vidaAdv+
  ". Energia "+energia+". Tempo "+tempo+" segundos. Rounds: você "+roundsJog+", adversário "+roundsAdv+".";}
 void atualizarStatus(){if(status!=null){status.setText("Você "+vidaJog+"  x  "+vidaAdv+" "+adversarios[adversario][0]
   +"\nEnergia "+energia+"   Tempo "+tempo);
  status.setContentDescription(placar());}}
 void tiqueTempo(){if(!lutando||!roundAtivo)return;if(pausado){h.postDelayed(this::tiqueTempo,500);return;}
  tempo--;atualizarStatus();
  if(tempo==10)falar("Dez segundos!");
  if(tempo<=0){fimRound(vidaJog>=vidaAdv,"Tempo esgotado!");return;}
  h.postDelayed(this::tiqueTempo,1000);}
 boolean podeAgir(long cooldown){long agora=System.currentTimeMillis();
  if(!roundAtivo||pausado)return false;
  
  if(agora-ultimoGolpe<cooldown)return false;ultimoGolpe=agora;return true;}
 void acao(String a){
  switch(a){
   case "vida":falar(placar());return;
   case "avancar":if(!podeAgir(350))return;if(distancia>0){distancia--;tocar("passos",0,0.7f);
     falar(distancia==0?"Colado nele!":distancia<=2?"Perto, pode bater!":"Avançando.");}else falar("Já está colado!");return;
   case "recuar":if(!podeAgir(350))return;if(distancia<5){distancia++;tocar("passos",0,0.7f);
     falar("Recuando.");}else falar("Já está longe!");return;
   case "defender":if(!roundAtivo||pausado)return;defesaAte=System.currentTimeMillis()+1000;
     tocar("defesa");falar("Defendendo!");return;
   case "soco":if(!podeAgir(450))return;golpeJogador("soco",2,6+rnd.nextInt(5),"Soco");return;
   case "chute":if(!podeAgir(700))return;golpeJogador("chute",3,9+rnd.nextInt(6),"Chute");return;
   case "pular":if(!podeAgir(900))return;tocar("pulo");falar("Pulou!");golpeJogador("impacto",3,12+rnd.nextInt(7),"Chute no ar");return;
   case "rasteira":if(!podeAgir(800))return;golpeJogador("chute",2,10+rnd.nextInt(6),"Rasteira");return;
   case "especial":if(!podeAgir(1200))return;
     if(energia<50){falar("Energia fraca, "+energia+". Bata mais para encher!");return;}
     energia-=50;tocar(lutadores[lutador][3],ladoAdv,1f);vibrar(120);
     h.postDelayed(()->danoNoAdversario(16+rnd.nextInt(9),lutadores[lutador][2],true),450);
     atualizarStatus();return;}}
 void golpeJogador(String som,int alcance,int dano,String nome){
  if(distancia>alcance){tocar("erro_ar");falar(nome+" no ar! Longe demais, avance!");return;}
  int defesaAdv=Integer.parseInt(adversarios[adversario][6]);
  if(rnd.nextInt(100)<defesaAdv){tocar("defesa",ladoAdv,1f);falar("Ele defendeu!");energia=Math.min(100,energia+4);return;}
  tocar(som,ladoAdv,1f);danoNoAdversario(dano,nome,false);}
 void danoNoAdversario(int dano,String nome,boolean especial){
  if(!roundAtivo)return;
  dano=(int)Math.round(dano*(0.7+Integer.parseInt(lutadores[lutador][4])*0.05));
  vidaAdv=Math.max(0,vidaAdv-dano);energia=Math.min(100,energia+(especial?0:9));
  tocar(rnd.nextBoolean()?"soco2":"impacto",ladoAdv,0.9f);tocar("grito",ladoAdv,0.7f);vibrar(60);
  if(especial&&lutadores[lutador][3].equals("vento")&&distancia<5){distancia++;falarDepois("O vento empurrou ele para longe!");}
  falar(nome+" acertou! "+adversarios[adversario][0]+" com "+vidaAdv+" de vida.");
  marcos();atualizarStatus();if(arena!=null)arena.invalidate();
  if(vidaAdv<=0)fimRound(true,"Nocaute!");}
 void marcos(){int pj=vidaJog*100/Math.max(1,vidaJogMax),pa=vidaAdv*100/Math.max(1,vidaAdvMax);
  for(int m:new int[]{75,50,25}){if(marcoAdv>m&&pa<=m&&vidaAdv>0)falarDepois("Ele está com "+pa+" por cento de vida!");
   if(marcoJog>m&&pj<=m&&vidaJog>0)falarDepois("Cuidado! Você está com "+pj+" por cento de vida!");}
  marcoAdv=Math.min(marcoAdv,pa);marcoJog=Math.min(marcoJog,pj);}
 void agendarAdversario(){if(!lutando||!roundAtivo)return;
  long base=Long.parseLong(adversarios[adversario][5]);
  h.postDelayed(this::turnoAdversario,(long)(base*(0.75+rnd.nextDouble()*0.6)));}
 void turnoAdversario(){if(!lutando||!roundAtivo)return;if(pausado){agendarAdversario();return;}
  String[] adv=adversarios[adversario];int agress=Integer.parseInt(adv[7]);
  // muda de lado às vezes, audível nos passos
  if(rnd.nextInt(100)<30){ladoAdv=ladoAdv>0?-0.7f:0.7f;tocar("passos",ladoAdv,0.9f);
   if(rnd.nextInt(100)<60)falar(ladoAdv>0?"Ele vem pela direita!":"Ele vem pela esquerda!");}
  int sorte=rnd.nextInt(100);
  if(distancia>3&&sorte<70){distancia--;tocar("passos",ladoAdv,1f);
   if(distancia==3)falar(ladoAdv>0?"Ele se aproxima pela direita!":"Ele se aproxima pela esquerda!");}
  else if(sorte<agress){prepararAtaque();}
  else if(sorte<agress+15&&distancia<5){distancia++;tocar("passos",ladoAdv,0.8f);falar("Ele recuou.");}
  else if(sorte<agress+25){tocar("defesa",ladoAdv,0.8f);}
  else if(distancia>0){distancia--;tocar("passos",ladoAdv,0.9f);}
  atualizarStatus();agendarAdversario();}
 void prepararAtaque(){String[] adv=adversarios[adversario];
  boolean especial=rnd.nextInt(100)<Math.min(38,18+adversario*2);
  ataquePendente=especial?"especial":(rnd.nextBoolean()?"soco":"chute");
  tocar("grito",ladoAdv,0.9f);
  falar(especial?"Ele prepara o especial! Defenda!":(ladoAdv>0?"Golpe vindo da direita!":"Golpe vindo da esquerda!"));
  h.postDelayed(this::executarAtaque,650);}
 void executarAtaque(){if(!lutando||!roundAtivo||ataquePendente==null)return;
  String tipo=ataquePendente;ataquePendente=null;String[] adv=adversarios[adversario];
  int danoBase=Integer.parseInt(adv[4]);boolean especial=tipo.equals("especial");
  int alcance=especial?5:(tipo.equals("soco")?2:3);
  if(distancia>alcance){tocar("erro_ar",ladoAdv,1f);falar("Ele errou! Longe demais.");return;}
  if(especial)tocar(adv[2],ladoAdv,1f);
  else tocar(tipo.equals("soco")?"soco":"chute",ladoAdv,1f);
  int dano=especial?danoBase+8+rnd.nextInt(7):danoBase+rnd.nextInt(5);
  boolean defendendo=System.currentTimeMillis()<defesaAte;
  if(defendendo){dano=Math.max(1,dano/4);tocar("defesa",0,1f);falar("Você defendeu! Apanhou só "+dano+".");}
  vidaJog=Math.max(0,vidaJog-dano);energia=Math.min(100,energia+7);
  tocar("dano",0,0.9f);vibrar(defendendo?60:180);
  if(!defendendo)falar("Ele acertou! Você com "+vidaJog+" de vida.");
  marcos();atualizarStatus();if(arena!=null)arena.invalidate();
  if(vidaJog<=0)fimRound(false,"Você caiu!");}
 void fimRound(boolean jogadorVenceu,String motivo){if(!roundAtivo&&!lutando)return;
  roundAtivo=false;ataquePendente=null;tocar("queda",jogadorVenceu?ladoAdv:0,1f);tocar("gongo");
  if(jogadorVenceu){roundsJog++;tocar("aplausos",0,0.9f);}else roundsAdv++;
  falar(motivo+" Fim do round "+round+". Rounds: você "+roundsJog+", "+adversarios[adversario][0]+" "+roundsAdv+".");
  atualizarStatus();
  if(roundsJog>=2){h.postDelayed(()->{tocar("vitoria");tocar("aplausos",0,1f);vibrar(250);lutando=false;vitoriaLuta();},2200);return;}
  if(roundsAdv>=2){h.postDelayed(this::derrotaLuta,2200);return;}
  round++;h.postDelayed(this::novoRound,3000);}
 void vitoriaLuta(){
  if(!campeonato){ // luta rápida separada: não toca no campeonato
   LinearLayout l=tela("Você venceu a luta rápida!");
   String texto="Você venceu "+adversarios[adversario][0]+" por "+roundsJog+" rounds a "+roundsAdv+
    " na luta rápida separada. Seu campeonato salvo continua do mesmo jeito, sem mistura.";
   info.setText(texto);falar(texto);
   botao(l,"Outra luta rápida separada",v->escolherLutador(false));
   botao(l,"Voltar ao menu",v->menu());return;}
  vitoriasCamp++;
  boolean ultimo=adversario>=adversarios.length-1;
  if(ultimo){
   prefs.edit().putBoolean("camp_salvo",false).putInt("progresso",0)
    .putInt("camp_adversario",0).putInt("camp_vitorias",0).apply();
   LinearLayout l=tela("Campeão do mundo!");
   String texto="Você derrotou o Coronel Tempestade, venceu os "+adversarios.length+
    " adversários pelo mundo todo e é o campeão mundial do "+NOME+"! A torcida do mundo inteiro gritando seu nome. Parabéns, "+lutadores[lutador][0]+"!";
   info.setText(texto);falar(texto);tocar("aplausos",0,1f);
   botao(l,"Jogar campeonato mundial",v->escolherLutador(true));
   botao(l,"Voltar ao menu",v->menu());return;}
  adversario++; // próximo adversário já fica salvo antes da tela entre lutas
  salvarCampeonato(false);
  entreLutas(); }
 void entreLutas(){entreLutas=true;final int gen=++geracaoEntre;
  LinearLayout l=tela("Próximo adversário");
  String texto="Vitória limpa! A torcida vai ao delírio! "+vitoriasCamp+(vitoriasCamp==1?" vitória":" vitórias")+" no campeonato mundial. "+
   "Próximo país: "+adversarios[adversario][8]+", cenário: "+adversarios[adversario][9]+
   ". Próximo adversário: "+adversarios[adversario][0]+", "+adversarios[adversario][1]+
   ". Luta "+(adversario+1)+" de "+adversarios.length+". Já vai começar. "+
   "Se quiser parar aqui, aperte Salvar campeonato.";
  info.setText(texto);falar(texto);
  botao(l,"Salvar campeonato e parar aqui",v->{geracaoEntre++;entreLutas=false;salvarCampeonato(true);
   botao(l,"Continuar campeonato agora, contra "+adversarios[adversario][0],vv->comecarProximaLuta());
   botao(l,"Voltar ao menu",vv->menu());});
  botao(l,"Lutar agora contra "+adversarios[adversario][0],v->comecarProximaLuta());
  botao(l,"Voltar ao menu",v->menu());
  h.postDelayed(()->{if(entreLutas&&gen==geracaoEntre)comecarProximaLuta();},9000);}
 void comecarProximaLuta(){if(!entreLutas)return;entreLutas=false;geracaoEntre++;
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  falar("Luta "+(adversario+1)+" de "+adversarios.length+", no país "+adversarios[adversario][8]+", cenário: "+adversarios[adversario][9]+". "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3800);}
 void derrotaLuta(){lutando=false;tocar("derrota");
  LinearLayout l=tela("Você perdeu");
  String texto;
  if(campeonato){salvarCampeonato(false);
   texto="Fim da campanha por enquanto. "+adversarios[adversario][0]+" venceu por "+roundsAdv+" rounds a "+roundsJog+
    ". Você parou no adversário "+(adversario+1)+" de "+adversarios.length+", com "+vitoriasCamp+
    " vitórias. Seu campeonato ficou salvo aqui: tente de novo agora ou continue depois pelo menu.";
  }else texto=adversarios[adversario][0]+" venceu a luta rápida separada por "+roundsAdv+" rounds a "+roundsJog+
    ". Seu campeonato salvo não foi alterado.";
  info.setText(texto);falar(texto);
  botao(l,"Tentar de novo contra "+adversarios[adversario][0],
   v->{roundsJog=0;roundsAdv=0;round=1;energia=30;telaLuta();novoRound();});
  if(campeonato)botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Trocar de lutador",v->escolherLutador(campeonato,campeonato));
  botao(l,"Voltar ao menu",v->menu());}
 protected void onPause(){super.onPause();if(lutando)pausado=true;
  if(torcidaFundo!=null&&torcidaFundo.isPlaying())torcidaFundo.pause();}
 protected void onResume(){super.onResume();
  if(torcidaFundo!=null&&lutando&&roundAtivo)try{torcidaFundo.start();}catch(Exception e){}}
 protected void onDestroy(){pararTudo();if(tts!=null)tts.shutdown();if(pool!=null)pool.release();super.onDestroy();}
 class ArenaView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  ArenaView(Context c){super(c);}
  protected void onDraw(Canvas cv){super.onDraw(cv);int w=getWidth(),hgt=getHeight();
   p.setColor(Color.rgb(70,130,200));cv.drawRect(0,0,w,hgt,p); // céu
   p.setColor(Color.rgb(70,70,80));cv.drawRect(0,hgt*0.75f,w,hgt,p); // asfalto da rua
   p.setColor(Color.WHITE);for(int i=0;i<6;i++)cv.drawRect(i*w/6+10,hgt*0.87f,i*w/6+w/12,hgt*0.87f+8,p); // faixa da rua
   // torcida: bolinhas coloridas atrás
   Random r=new Random(7);
   for(int i=0;i<70;i++){p.setColor(Color.rgb(120+r.nextInt(120),80+r.nextInt(100),60+r.nextInt(100)));
    cv.drawCircle(r.nextInt(Math.max(1,w)),r.nextInt(Math.max(1,(int)(hgt*0.35f))),8+r.nextInt(8),p);}
   desenharLutador(cv,w*0.30f,hgt*0.78f,Color.rgb(40,90,220),vidaJog);
   desenharLutador(cv,w*0.70f,hgt*0.78f,Color.rgb(200,40,40),vidaAdv);
   // barras de vida
   p.setColor(Color.GREEN);cv.drawRect(20,16,20+(w/2-40)*Math.max(0,vidaJog)/Math.max(1,vidaJogMax),40,p);
   p.setColor(Color.RED);float larg=(w/2-40)*Math.max(0,vidaAdv)/Math.max(1,vidaAdvMax);
   cv.drawRect(w-20-larg,16,w-20,40,p);}
  void desenharLutador(Canvas cv,float x,float base,int cor,int vida){
   float queda=vida<=0?base*0.12f:0;
   p.setColor(cor);cv.drawCircle(x,base-150+queda,42,p);              // cabeça
   p.setStrokeWidth(26);p.setStrokeCap(Paint.Cap.ROUND);
   cv.drawLine(x,base-110+queda,x,base-20+queda,p);                    // tronco
   cv.drawLine(x,base-90+queda,x+70,base-120+queda,p);                // braço soco
   cv.drawLine(x,base-90+queda,x-55,base-55+queda,p);                 // outro braço
   cv.drawLine(x,base-20+queda,x-45,base+queda,p);                    // perna
   cv.drawLine(x,base-20+queda,x+50,base+queda,p);}}}
