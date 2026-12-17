import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Parking {
    final Connection db;
    final String key = UUID.randomUUID().toString();
    Parking(String file) throws Exception {
        Class.forName("org.sqlite.JDBC");
        db=DriverManager.getConnection("jdbc:sqlite:"+file);
        sql("CREATE TABLE IF NOT EXISTS residents(unit TEXT PRIMARY KEY)");
        sql("CREATE TABLE IF NOT EXISTS permits(plate TEXT PRIMARY KEY, unit TEXT NOT NULL, kind TEXT NOT NULL, expires INTEGER)");
        sql("CREATE TABLE IF NOT EXISTS visits(id INTEGER PRIMARY KEY, plate TEXT, bay INTEGER, arrival INTEGER, departure INTEGER, status TEXT)");
        sql("CREATE UNIQUE INDEX IF NOT EXISTS one_bay ON visits(bay) WHERE departure IS NULL");
        sql("CREATE UNIQUE INDEX IF NOT EXISTS one_plate ON visits(plate) WHERE departure IS NULL");
    }
    PreparedStatement prepare(String query,Object...args)throws SQLException{
        var st=db.prepareStatement(query);
        for(int i=0;i<args.length;i++) st.setObject(i+1,args[i]);
        return st;
    }
    void sql(String query,Object...args)throws SQLException{
        try(var st=prepare(query,args)){st.executeUpdate();}
    }
    String scalar(String query,Object...args)throws SQLException{
        try(var st=prepare(query,args);var r=st.executeQuery()){return r.next()?r.getString(1):null;}
    }
    static void require(boolean ok,String msg){if(!ok)throw new IllegalArgumentException(msg);}
    static String plate(Map<String,String> m){
        String p=m.getOrDefault("plate","").strip().toUpperCase(Locale.ROOT);
        require(p.matches("DEMO-[0-9]{3}"),"Use DEMO- followed by three digits.");
        return p;
    }
    String check(String p,long at)throws SQLException{
        if(p==null)return "Review";
        var k=scalar("SELECT kind FROM permits WHERE plate=? AND (expires IS NULL OR expires>?)",p,at);
        return k==null?"Unverified":k;
    }
    void update(String op,Map<String,String> m,long now)throws SQLException{
        switch(op){
            case "permit" -> {
                String p=plate(m), unit=m.getOrDefault("unit",""),k=m.get("kind");
                require(unit.matches("[0-9]{1,4}"),"Use a fictional unit number.");
                require("Resident".equals(k)||"Visitor".equals(k),"Choose permit type.");
                sql("INSERT OR IGNORE INTO residents VALUES(?)",unit);
                sql("INSERT OR REPLACE INTO permits VALUES(?,?,?,?)",p,unit,k,k.equals("Visitor")?now+86400:null);
                sql("UPDATE visits SET status=? WHERE plate=? AND departure IS NULL",k,p);
            }
            case "revoke" -> {
                String p=plate(m);
                sql("DELETE FROM permits WHERE plate=?",p);
                sql("UPDATE visits SET status='Unverified' WHERE plate=? AND departure IS NULL",p);
            }
            case "entry" -> {
                int b=Integer.parseInt(m.get("bay"));
                require(b>=1 && b<=24,"Choose bay 1 through 24.");
                String p=m.getOrDefault("plate","").isBlank()?null:plate(m);
                String current=scalar("SELECT bay FROM visits WHERE plate=? AND departure IS NULL",p);
                if(current!=null && Integer.parseInt(current)==b)return;
                require(current==null,"This vehicle already has an open visit.");
                require(scalar("SELECT id FROM visits WHERE bay=? AND departure IS NULL",b)==null,"This bay already has an open visit.");
                sql("INSERT INTO visits(plate,bay,arrival,status) VALUES(?,?,?,?)",p,b,now,check(p,now));
            }
            case "correct","exit" -> {
                int id=Integer.parseInt(m.get("id"));
                String arrival=scalar("SELECT arrival FROM visits WHERE id=? AND departure IS NULL",id);
                require(arrival!=null && Long.parseLong(arrival)<=now,"Visit closed or invalid time.");
                if(op.equals("correct")){
                    String p=plate(m);
                    require(scalar("SELECT id FROM visits WHERE plate=? AND departure IS NULL AND id<>?",p,id)==null,"Plate already in use.");
                    sql("UPDATE visits SET plate=?,status=? WHERE id=?",p,check(p,now),id);
                }else{
                    String p=scalar("SELECT plate FROM visits WHERE id=?",id);
                    require(plate(m).equals(p),"Confirm the matching plate before exit.");
                    sql("UPDATE visits SET departure=?,status=? WHERE id=?",now,check(p,now),id);
                }
            }
            case "state" -> {}
            default -> throw new IllegalArgumentException("Unknown operation");
        }
    }
    // Only validated plate, unit, status, numeric or constant values enter this JSON.
    String rows(String query)throws SQLException{
        var out=new StringJoiner(",","[","]");
        try(var st=prepare(query);var r=st.executeQuery()){
            while(r.next()){
                var row=new StringJoiner(",","[","]");
                for(int i=1;i<=r.getMetaData().getColumnCount();i++)
                    row.add("\""+Objects.toString(r.getString(i),"")+"\"");
                out.add(row.toString());
            }
        }
        return out.toString();
    }
    synchronized String process(String op,Map<String,String> m,long now)throws SQLException{
        db.setAutoCommit(false);
        try{
            update(op,m,now);
            sql("UPDATE visits SET status='Unverified' WHERE departure IS NULL AND status='Visitor' AND plate IN (SELECT plate FROM permits WHERE expires<=?)",now);
            String result="{\"visits\":"+rows("SELECT id,plate,bay,arrival,departure,status FROM visits ORDER BY id DESC")+
                ",\"permits\":"+rows("SELECT plate,unit,kind,expires FROM permits ORDER BY plate")+"}";
            db.commit();return result;
        }catch(Exception e){db.rollback();throw e;}finally{db.setAutoCommit(true);}
    }
    static void send(HttpExchange x,int code,String type,byte[] data)throws IOException{
        var h=x.getResponseHeaders();h.set("Content-Type",type+"; charset=utf-8");
        h.set("Cache-Control","no-store");h.set("X-Frame-Options","DENY");h.set("Referrer-Policy","no-referrer");
        x.sendResponseHeaders(code,data.length);x.getResponseBody().write(data);
    }
    HttpServer start(int port)throws IOException{
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        String host="127.0.0.1:"+server.getAddress().getPort();
        server.createContext("/",x->{
            try(x){
                String path=x.getRequestURI().getPath();
                var headers=x.getRequestHeaders();
                if(!host.equals(headers.getFirst("Host"))){send(x,403,"text/plain",new byte[0]);return;}
                if(path.equals("/")||path.equals("/demo")){
                    send(x,200,"text/html",Files.readAllBytes(Path.of(path.equals("/")?"desk.html":"index.html")));return;
                }
                if(!path.equals("/api")||!x.getRequestMethod().equals("POST")||!key.equals(headers.getFirst("X-Desk-Key"))){
                    send(x,403,"text/plain","Start the desk again to sign in.".getBytes(UTF_8));return;
                }
                try{
                    var m=new HashMap<String,String>();
                    for(String pair:new String(x.getRequestBody().readNBytes(2048),UTF_8).split("&")){
                        var kv=pair.split("=",2);if(kv.length==2)m.put(kv[0],URLDecoder.decode(kv[1],UTF_8));
                    }
                    String data=process(m.getOrDefault("op",""),m,Instant.now().getEpochSecond());
                    send(x,200,"application/json",data.getBytes(UTF_8));
                }catch(IllegalArgumentException e){send(x,400,"text/plain",e.getMessage().getBytes(UTF_8));}
                catch(SQLException e){send(x,500,"text/plain","Could not save changes.".getBytes(UTF_8));}
            }
        });
        server.start();return server;
    }
    public static void main(String[] args)throws Exception{
        Parking app=new Parking("parking.db");
        var server=app.start(0);
        String url="http://127.0.0.1:"+server.getAddress().getPort()+"/#"+app.key;
        System.out.println("Private local session. Open this link on this computer only. Press Ctrl+C to stop.");
        System.out.println(url);
        if(args.length>0 && args[0].equals("--open") && java.awt.Desktop.isDesktopSupported())
            java.awt.Desktop.getDesktop().browse(URI.create(url));
    }
}
