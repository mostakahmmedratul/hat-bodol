package bd.hatbodol.core;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(MarketplaceServiceTest.TestConfig.class)
class MarketplaceServiceTest {
 @Configuration @EnableTransactionManagement static class TestConfig {
  @Bean DataSource dataSource(){var ds=new DriverManagerDataSource("jdbc:h2:mem:hat_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","sa","");new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(ds);return ds;}
  @Bean JdbcTemplate jdbc(DataSource ds){return new JdbcTemplate(ds);}
  @Bean DataSourceTransactionManager transactionManager(DataSource ds){return new DataSourceTransactionManager(ds);}
  @Bean PasswordEncoder passwords(){return new BCryptPasswordEncoder(4);}
  @Bean MarketplaceService marketplace(JdbcTemplate j,PasswordEncoder p){return new MarketplaceService(j,p);}
 }
 @Autowired MarketplaceService s;
 static final String PW="long-password-123!";
 String user(){String email=UUID.randomUUID()+"@example.com";s.register(email,PW,"Test person","Dhaka");return email;}
 byte[] photo(){try{var out=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB),"png",out);return out.toByteArray();}catch(Exception e){throw new IllegalStateException(e);}}
 MarketplaceService.Product item(String owner,String title){return s.createProduct(owner,title,"Electronics","Working item","GOOD",new BigDecimal("123"),"Other electronics",photo());}
 @Test void exchangeCounterReviewPrivacy(){String a=user(),b=user(),c=user();var keyboard=item(a,"Keyboard");var headphones=item(b,"Headphones");var mouse=item(b,"Mouse");
  s.updateProfile(a,"Alice","Dhaka","Bio","123 fake contact",true);assertEquals("",s.profileById(b,s.profile(a).id()).contact());
  var offer=s.createOffer(b,keyboard.id(),List.of(headphones.id(),mouse.id()),"Swap");assertThrows(ResponseStatusException.class,()->s.offer(c,offer.id()));
  assertThrows(ResponseStatusException.class,()->s.decide(b,offer.id(),"ACCEPT"));
  var counter=s.counter(a,offer.id(),List.of(keyboard.id()),List.of(headphones.id()),"Just headphones");assertEquals(2,counter.revisions().size());
  assertThrows(ResponseStatusException.class,()->s.decide(b,offer.id(),offer.revisions().get(0).id(),"ACCEPT"));assertEquals("ACCEPTED",s.decide(b,offer.id(),counter.revisions().get(1).id(),"ACCEPT").status());var ex=s.exchanges(a).get(0);assertEquals(headphones.id(),ex.offered().get(0).id());assertEquals(keyboard.id(),ex.requested().get(0).id());assertEquals("RESERVED",s.myProducts(a).get(0).status());assertEquals("123 fake contact",s.profileById(b,s.profile(a).id()).contact());
  assertThrows(ResponseStatusException.class,()->s.review(a,ex.id(),5,"Premature"));assertThrows(ResponseStatusException.class,()->s.confirm(a,ex.id()));
  s.handoverPlan(a,ex.id(),"Public meetup");assertThrows(ResponseStatusException.class,()->s.confirm(a,ex.id(),""));assertEquals("PENDING_HANDOVER",s.confirm(a,ex.id()).status());assertEquals("COMPLETED",s.confirm(b,ex.id()).status());
  s.review(a,ex.id(),5,"Great");assertThrows(ResponseStatusException.class,()->s.review(a,ex.id(),4,"Duplicate"));assertEquals(1,s.profile(b).completed());assertEquals(5,s.profile(b).rating());assertEquals("",s.profileById(b,s.profile(a).id()).contact());
 }
 @Test void conflictingAcceptsAndCancellation()throws Exception{String a=user(),b=user(),c=user();var target=item(a,"Monitor");var x=item(b,"Camera");var y=item(c,"Radio");
  var o1=s.createOffer(b,target.id(),List.of(x.id()),"");var o2=s.createOffer(c,target.id(),List.of(y.id()),"");
  ExecutorService pool=Executors.newFixedThreadPool(2);try{CountDownLatch gate=new CountDownLatch(1);Callable<Boolean> first=()->{gate.await();try{s.decide(a,o1.id(),"ACCEPT");return true;}catch(ResponseStatusException e){return false;}};Callable<Boolean> second=()->{gate.await();try{s.decide(a,o2.id(),"ACCEPT");return true;}catch(ResponseStatusException e){return false;}};var f1=pool.submit(first);var f2=pool.submit(second);gate.countDown();assertNotEquals(f1.get(10,TimeUnit.SECONDS),f2.get(10,TimeUnit.SECONDS));}finally{pool.shutdownNow();}
  var exchange=s.exchanges(a).get(0);assertEquals("CANCELLED",s.cancelExchange(a,exchange.id()).status());assertEquals("ACTIVE",s.myProducts(a).get(0).status());
 }
 @Test void blockAndMediaAndModeration(){String a=user(),b=user(),admin=user();var target=item(a,"Calculator");var y=item(b,"Radio");
  assertEquals(1,s.gallery(b,target.id()).size());s.addPhoto(a,target.id(),photo());assertEquals(2,s.gallery(b,target.id()).size());assertThrows(ResponseStatusException.class,()->s.addPhoto(b,target.id(),photo()));
  s.block(a,s.profile(b).id());assertThrows(ResponseStatusException.class,()->s.createOffer(b,target.id(),List.of(y.id()),""));assertThrows(ResponseStatusException.class,()->s.media(b,target.id()));s.unblock(a,s.profile(b).id());
  s.report(b,"PRODUCT",target.id(),"Unsafe example listing");assertThrows(ResponseStatusException.class,()->s.reports(a));assertThrows(ResponseStatusException.class,()->s.removeListing(admin,target.id()));
  String adminEmail=UUID.randomUUID()+"@example.com";s.ensureAdmin(adminEmail,PW);var report=s.reports(adminEmail).stream().filter(r->r.targetId()==target.id()).findFirst().orElseThrow();assertThrows(ResponseStatusException.class,()->s.reportDetail(b,report.id()));var detail=s.reportDetail(adminEmail,report.id());assertEquals(target.id(),detail.product().id());assertEquals("",detail.user().contact());assertTrue(s.adminMedia(adminEmail,target.id()).length>0);s.moderate(adminEmail,report.id(),"REMOVE_LISTING","Removed in test");assertEquals("REMOVED",s.myProducts(a).get(0).status());assertThrows(ResponseStatusException.class,()->s.media(b,target.id()));s.suspend(adminEmail,s.profile(b).id(),true);assertThrows(ResponseStatusException.class,()->s.profile(b));assertThrows(ResponseStatusException.class,()->s.profileById(b,s.profile(a).id()));assertThrows(ResponseStatusException.class,()->s.reviews(b,s.profile(a).id()));
 }

 @Test void offeredSideConflictIsAtomic(){
  String a=user(),b=user(),c=user();
  var left=item(a,"Monitor");var right=item(c,"Tablet");var shared=item(b,"Camera");var spare=item(b,"Cable");
  var offer1=s.createOffer(b,left.id(),List.of(shared.id(),spare.id()),"Bundle");
  var offer2=s.createOffer(b,right.id(),List.of(shared.id()),"Competing offered item");
  s.decide(c,offer2.id(),offer2.revisions().getLast().id(),"ACCEPT");
  assertThrows(ResponseStatusException.class,()->s.decide(a,offer1.id(),offer1.revisions().getLast().id(),"ACCEPT"));
  assertEquals("ACTIVE",s.myProducts(a).stream().filter(p->p.id()==left.id()).findFirst().orElseThrow().status());
  assertEquals("ACTIVE",s.myProducts(b).stream().filter(p->p.id()==spare.id()).findFirst().orElseThrow().status());
  assertEquals("RESERVED",s.myProducts(b).stream().filter(p->p.id()==shared.id()).findFirst().orElseThrow().status());
 }
 @Test void cancellationAfterFirstConfirmationRequiresAdmin(){
  String a=user(),b=user();
  var target=item(a,"Book");var offered=item(b,"Headphones");
  var offer=s.createOffer(b,target.id(),List.of(offered.id()),"");
  s.decide(a,offer.id(),offer.revisions().getLast().id(),"ACCEPT");
  var exchange=s.exchanges(a).getFirst();
  s.handoverPlan(a,exchange.id(),"Meet at library");
  s.confirm(a,exchange.id(),"Meet at library");
  assertEquals("DISPUTED",s.cancelExchange(b,exchange.id()).status());
  assertEquals("RESERVED",s.myProducts(a).getFirst().status());
  assertEquals("RESERVED",s.myProducts(b).getFirst().status());
  assertThrows(ResponseStatusException.class,()->s.confirm(b,exchange.id(),"Meet at library"));
  String adminEmail=UUID.randomUUID()+"@example.com";s.ensureAdmin(adminEmail,PW);
  var report=s.reports(adminEmail).stream().filter(r->r.kind().equals("EXCHANGE")&&r.targetId()==exchange.id()).findFirst().orElseThrow();
  s.moderate(adminEmail,report.id(),"CANCEL_EXCHANGE","Confirmed cancellation in test");
  assertEquals("ACTIVE",s.myProducts(a).getFirst().status());
  assertEquals("ACTIVE",s.myProducts(b).getFirst().status());
 }
}
