import java.util.*;
import java.nio.file.*;
import java.net.*;
import java.net.http.*;
class DeskTest {
 public static void main(String[] args)throws Exception{
  Path f=Files.createTempFile("desk",".db");
  Parking p=new Parking(f.toString());
  var a=Map.of("bay","9","plate","DEMO-042");
  var g=Map.of("unit","204","plate","DEMO-042","kind","Visitor");
  p.process("entry",Map.of("bay","9"),1000);
  assert p.scalar("select status from visits").equals("Review");
  p.process("correct",Map.of("id","1","plate","DEMO-042"),1060);
  p.process("entry",a,1100);
  assert p.scalar("select count(*) from visits").equals("1");
  p.process("permit",g,1200);
  assert p.scalar("select status from visits").equals("Visitor");
  p.db.close();
  p=new Parking(f.toString());
  assert p.scalar("select arrival from visits").equals("1000");
  try{p.process("exit",Map.of("id","1","plate","DEMO-011"),1300);throw new AssertionError();}catch(IllegalArgumentException ok){}
  assert p.scalar("select departure from visits")==null;
  p.process("exit",Map.of("id","1","plate","DEMO-042"),10300);
  assert p.scalar("select (departure-arrival)/60 from visits").equals("155");
  p.process("entry",a,88000);
  assert p.scalar("select status from visits where id=2").equals("Unverified");
  p.process("permit",Map.of("unit","204","plate","DEMO-042","kind","Resident"),88100);
  assert p.scalar("select status from visits where id=2").equals("Resident");
  p.process("revoke",a,88200);
  assert p.scalar("select status from visits where id=2").equals("Unverified");
  assert p.scalar("select status from visits where id=1").equals("Visitor");
  var server=p.start(0);
  try{
   String url="http://127.0.0.1:"+server.getAddress().getPort();
   var http=HttpClient.newHttpClient();
   var get=HttpRequest.newBuilder(URI.create(url)).GET().build();
   assert http.send(get,HttpResponse.BodyHandlers.ofString()).body().contains("Permit desk");
   var post=HttpRequest.newBuilder(URI.create(url+"/api")).POST(HttpRequest.BodyPublishers.ofString("op=state"));
   assert http.send(post.build(),HttpResponse.BodyHandlers.ofString()).statusCode()==403;
   var result=http.send(post.header("X-Desk-Key",p.key).build(),HttpResponse.BodyHandlers.ofString());
   assert result.statusCode()==200 && result.body().contains("DEMO-042");
  }finally{server.stop(0);p.db.close();Files.delete(f);}
  System.out.println("PASS: saved visits, permits, timing, restart, HTTP and session checks");
 }
}
