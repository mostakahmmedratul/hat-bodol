package bd.hatbodol.api;

import bd.hatbodol.core.MarketplaceService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.math.BigDecimal;
import java.util.*;

@RestController
public class MarketplaceApi {
 private final MarketplaceService s;
 public MarketplaceApi(MarketplaceService s){this.s=s;}
 private String who(Principal p){if(p==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Sign in required");return p.getName();}
 public record Register(String email,String password,String name,String location){}
 public record ProfileInput(String name,String location,String bio,String contact,boolean shareContact){}
 public record OfferInput(long targetId,List<Long> itemIds,String message){}
 public record CounterInput(long expectedRevisionId,List<Long> offeredIds,List<Long> requestedIds,String message){}
 public record Decision(long expectedRevisionId,String decision){}
 public record Plan(String expectedPlan,String plan){}
 public record Confirmation(String expectedPlan){}
 public record ReviewInput(int rating,String feedback){}
 public record ReportInput(String kind,long targetId,String reason){}
 public record Moderation(String action,String note){}
 public record Chat(String text){}
 public record Suspension(boolean suspended){}
 @GetMapping("/api/public/csrf") public Map<String,String> csrf(org.springframework.security.web.csrf.CsrfToken token){return Map.of("parameter",token.getParameterName(),"header",token.getHeaderName(),"token",token.getToken());}
 @PostMapping("/api/public/register") @ResponseStatus(HttpStatus.CREATED) public void register(@RequestBody Register r){s.register(r.email(),r.password(),r.name(),r.location());}
 @GetMapping("/api/profile") public Object profile(Principal p){return s.profile(who(p));}
 @PutMapping("/api/profile") public Object update(Principal p,@RequestBody ProfileInput r){String email=who(p);s.updateProfile(email,r.name(),r.location(),r.bio(),r.contact(),r.shareContact());return s.profile(email);}
 @GetMapping("/api/users/{id}") public Object profileById(Principal p,@PathVariable long id){return s.profileById(who(p),id);}
 @GetMapping("/api/users/{id}/reviews") public Object reviews(Principal p,@PathVariable long id){return s.reviews(who(p),id);}
 @GetMapping("/api/products") public Object browse(Principal p,@RequestParam(defaultValue="") String query,@RequestParam(defaultValue="") String category,@RequestParam(defaultValue="") String condition,@RequestParam(defaultValue="") String location){return s.browse(who(p),query,category,condition,location);}
 @GetMapping("/api/products/mine") public Object mine(Principal p){return s.myProducts(who(p));}
 @GetMapping("/api/products/{id}") public Object product(Principal p,@PathVariable long id){return s.product(who(p),id);}
 @PostMapping(value="/api/products",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED) public Object createProduct(Principal p,@RequestParam String title,@RequestParam String category,@RequestParam String description,@RequestParam String condition,@RequestParam(required=false) BigDecimal estimatedValue,@RequestParam(defaultValue="") String preference,@RequestParam MultipartFile image){return s.createProduct(who(p),title,category,description,condition,estimatedValue,preference,image);}
 @PutMapping(value="/api/products/{id}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Object updateProduct(Principal p,@PathVariable long id,@RequestParam String title,@RequestParam String category,@RequestParam String description,@RequestParam String condition,@RequestParam(required=false) BigDecimal estimatedValue,@RequestParam(defaultValue="") String preference,@RequestParam(required=false) MultipartFile image){return s.updateProduct(who(p),id,title,category,description,condition,estimatedValue,preference,image);}
 @DeleteMapping("/api/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteProduct(Principal p,@PathVariable long id){s.deleteProduct(who(p),id);}
 @GetMapping("/media/{id}") public ResponseEntity<byte[]> photo(Principal p,@PathVariable long id){return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).header("X-Content-Type-Options","nosniff").cacheControl(CacheControl.noStore()).body(s.media(who(p),id));}

 @GetMapping("/api/products/{id}/photos") public Object gallery(Principal p,@PathVariable long id){return s.gallery(who(p),id);}
 @PostMapping(value="/api/products/{id}/photos",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Object addPhoto(Principal p,@PathVariable long id,@RequestParam MultipartFile image) throws java.io.IOException{return Map.of("url",s.addPhoto(who(p),id,image.getBytes()));}
 @GetMapping("/media/gallery/{id}") public ResponseEntity<byte[]> galleryImage(Principal p,@PathVariable long id){return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).header("X-Content-Type-Options","nosniff").cacheControl(CacheControl.noStore()).body(s.galleryPhoto(who(p),id));}

 @GetMapping("/media/revision/{revisionId}/{productId}") public ResponseEntity<byte[]> revisionImage(Principal p,@PathVariable long revisionId,@PathVariable long productId){return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).header("X-Content-Type-Options","nosniff").cacheControl(CacheControl.noStore()).body(s.revisionPhoto(who(p),revisionId,productId));}
 @GetMapping("/api/offers") public Object offers(Principal p){return s.offers(who(p));}
 @GetMapping("/api/offers/{id}") public Object offer(Principal p,@PathVariable long id){return s.offer(who(p),id);}
 @PostMapping("/api/offers") @ResponseStatus(HttpStatus.CREATED) public Object createOffer(Principal p,@RequestBody OfferInput r){return s.createOffer(who(p),r.targetId(),r.itemIds(),r.message());}
 @PostMapping("/api/offers/{id}/counter") public Object counter(Principal p,@PathVariable long id,@RequestBody CounterInput r){return s.counter(who(p),id,r.expectedRevisionId(),r.offeredIds(),r.requestedIds(),r.message());}
 @PostMapping("/api/offers/{id}/decision") public Object decide(Principal p,@PathVariable long id,@RequestBody Decision r){return s.decide(who(p),id,r.expectedRevisionId(),r.decision());}
 @GetMapping("/api/exchanges") public Object exchanges(Principal p){return s.exchanges(who(p));}
 @GetMapping("/api/exchanges/{id}") public Object exchange(Principal p,@PathVariable long id){return s.exchange(who(p),id);}
 @PostMapping("/api/exchanges/{id}/plan") public Object plan(Principal p,@PathVariable long id,@RequestBody Plan r){return s.handoverPlan(who(p),id,r.expectedPlan(),r.plan());}
 @PostMapping("/api/exchanges/{id}/confirm") public Object confirm(Principal p,@PathVariable long id,@RequestBody Confirmation r){return s.confirm(who(p),id,r.expectedPlan());}
 @PostMapping("/api/exchanges/{id}/cancel") public Object cancel(Principal p,@PathVariable long id){return s.cancelExchange(who(p),id);}
 @PostMapping("/api/exchanges/{id}/reviews") @ResponseStatus(HttpStatus.CREATED) public void review(Principal p,@PathVariable long id,@RequestBody ReviewInput r){s.review(who(p),id,r.rating(),r.feedback());}
 @GetMapping("/api/exchanges/{id}/messages") public Object messages(Principal p,@PathVariable long id){return s.messages(who(p),id);}
 @PostMapping("/api/exchanges/{id}/messages") @ResponseStatus(HttpStatus.CREATED) public void message(Principal p,@PathVariable long id,@RequestBody Chat r){s.sendMessage(who(p),id,r.text());}
 @GetMapping("/api/notifications") public Object notices(Principal p){return s.notifications(who(p));}
 @PostMapping("/api/notifications/{id}/read") public void read(Principal p,@PathVariable long id){s.readNotice(who(p),id);}
 @PostMapping("/api/reports") @ResponseStatus(HttpStatus.CREATED) public void report(Principal p,@RequestBody ReportInput r){s.report(who(p),r.kind(),r.targetId(),r.reason());}
 @GetMapping("/api/blocks") public Object blocks(Principal p){return s.blocked(who(p));}
 @PostMapping("/api/blocks/{id}") public void block(Principal p,@PathVariable long id){s.block(who(p),id);}
 @DeleteMapping("/api/blocks/{id}") public void unblock(Principal p,@PathVariable long id){s.unblock(who(p),id);}

 @GetMapping("/media/admin/{id}") public ResponseEntity<byte[]> adminPhoto(Principal p,@PathVariable long id){return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.noStore()).header("X-Content-Type-Options","nosniff").body(s.adminMedia(who(p),id));}
 @GetMapping("/api/admin/reports/{id}") public Object reportDetail(Principal p,@PathVariable long id){return s.reportDetail(who(p),id);}
 @GetMapping("/api/admin/reports") public Object reports(Principal p){return s.reports(who(p));}
 @PostMapping("/api/admin/reports/{id}") public void moderate(Principal p,@PathVariable long id,@RequestBody Moderation r){s.moderate(who(p),id,r.action(),r.note());}
 @GetMapping("/api/admin/users") public Object users(Principal p){return s.users(who(p));}
 @PostMapping("/api/admin/users/{id}/suspension") public void suspend(Principal p,@PathVariable long id,@RequestBody Suspension r){s.suspend(who(p),id,r.suspended());}
 @DeleteMapping("/api/admin/products/{id}") public void remove(Principal p,@PathVariable long id){s.removeListing(who(p),id);}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<Map<String,String>> domainError(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",Objects.toString(e.getReason(),"Request failed")));}
}
