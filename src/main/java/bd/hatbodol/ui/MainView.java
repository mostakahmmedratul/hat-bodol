package bd.hatbodol.ui;

import bd.hatbodol.core.MarketplaceService;
import bd.hatbodol.core.MarketplaceService.*;
import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.*;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;
import java.util.function.*;

@Route("")
@PageTitle("Marketplace | Hat-bodol")
@PermitAll
public class MainView extends VerticalLayout {
    private final MarketplaceService svc;
    private final String email;
    private final Profile me;
    private final Div body=new Div();
    private final Div navigation=new Div();
    private String active="Marketplace";
    private static final String[] CATEGORIES={"Electronics","Books & education","Fashion & lifestyle","Home & living","Sports & hobbies","Other"};
    private static final String[] CONDITIONS={"NEW","LIKE_NEW","GOOD","FAIR","POOR"};
    public MainView(MarketplaceService svc, AuthenticationContext auth) {
        this.svc=svc; email=auth.getAuthenticatedUser(UserDetails.class).orElseThrow().getUsername(); me=svc.profile(email);
        addClassName("app-shell"); setWidthFull(); setPadding(false); setSpacing(false);
        Div header=new Div(); header.addClassName("topbar");
        Span brand=new Span("Hat-bodol."); brand.addClassName("logo"); Span subtitle=new Span("TRADE MORE, WASTE LESS"); subtitle.addClassName("eyebrow");
        Div brandBox=new Div(brand,subtitle); brandBox.addClassName("brand-box");
        Span user=new Span(me.name()); Button logout=new Button("Sign out", e->auth.logout()); logout.addThemeVariants(ButtonVariant.TERTIARY);
        Div account=new Div(user,logout); account.addClassName("account"); header.add(brandBox,account);
        navigation.addClassName("navigation");
        for(String n:List.of("Marketplace","My items","Offers","Exchanges","Notifications","Profile")) navigation.add(nav(n));
        if("ADMIN".equals(me.role())) navigation.add(nav("Moderation"));
        body.addClassName("workspace");add(header,navigation,body); show("Marketplace");
    }
    private Button nav(String name){ Button b=new Button(name,e->show(name)); b.addClassName("nav-button"); b.getElement().setAttribute("data-page",name); return b; }
    private void show(String name) { active=name; navigation.getChildren().forEach(c->c.getElement().setAttribute("aria-current",name.equals(c.getElement().getAttribute("data-page"))?"page":"false")); body.removeAll();
        run(()->{switch(name){case "Marketplace"->market();case "My items"->items();case "Offers"->offers();case "Exchanges"->exchanges();case "Notifications"->notices();case "Profile"->profile();case "Moderation"->admin();default->market();}});
    }
    private void run(Runnable r){try{r.run();}catch(RuntimeException ex){Notification.show(RegisterView.safe(ex),5000,Notification.Position.MIDDLE);}}
    private Button button(String label,Runnable action){return new Button(label,e->run(action));}
    private Button primary(String label,Runnable action){Button b=button(label,action);b.addThemeVariants(ButtonVariant.PRIMARY);return b;}
    private Button danger(String label,Runnable action){Button b=button(label,action);b.addThemeVariants(ButtonVariant.ERROR);return b;}
    private void refresh(){show(active);}
    private Div row(Component... cs){Div d=new Div(cs);d.addClassName("action-row");return d;}
    private Div panel(Component... cs){Div d=new Div(cs);d.addClassName("panel");return d;}
    private Div grid(){Div d=new Div();d.addClassName("card-grid");return d;}
    private Span badge(String text){Span s=new Span(text==null?"":text.replace('_',' '));s.addClassName("badge");return s;}
    private Paragraph muted(String s){Paragraph p=new Paragraph(s);p.addClassName("muted");return p;}
    private String text(String s){return s==null?"":s;}
    private void heading(String label,String help){body.add(new H1(label),muted(help));}
    private void empty(Div into,String message){into.add(panel(muted(message)));}
    private ComboBox<String> options(String label,String[] values){ComboBox<String> c=new ComboBox<>(label);c.setItems(values);c.setClearButtonVisible(true);return c;}
    private String value(ComboBox<String> box){return box.getValue()==null?"":box.getValue();}
    private void market(){
        heading("Find your next favourite.","Swap items, not money. Browse real listings near you.");
        Div intro=new Div(new H2("Give something a second life."),new Paragraph("Find what you need from what someone else has."),primary("List an item",()->editProduct(null)));intro.addClassName("hero");body.add(intro);
        TextField query=new TextField("Search"); query.setPlaceholder("Try headphones or textbooks");
        ComboBox<String> cat=options("Category",CATEGORIES), cond=options("Condition",CONDITIONS);
        TextField location=new TextField("Area");location.setPlaceholder("e.g. Dhaka");
        Div results=grid();Runnable search=()->{results.removeAll();List<Product> products=svc.browse(email,query.getValue(),value(cat),value(cond),location.getValue());if(products.isEmpty())empty(results,"No matching listings. Try broader filters or list your own item.");else products.forEach(p->results.add(productCard(p,false)));};
        body.add(row(query,cat,cond,location,primary("Search",search)),results);search.run();
    }
    private Component productCard(Product p,boolean own){
        Div card=new Div();card.addClassName("product-card");
        if(p.imageUrl()!=null&&!p.imageUrl().isBlank()){Image img=new Image(p.imageUrl(),p.title());img.addClassName("product-image");card.add(img);}else {Div placeholder=new Div(new Span("No photo"));placeholder.addClassName("image-placeholder");card.add(placeholder);}
        Div content=new Div(badge(p.category()),new H3(p.title()),muted(p.location()+" · "+p.condition().replace('_',' ')),new Paragraph("Looking for: "+text(p.preference())),badge(p.status()));
        content.addClassName("product-content");if(!Set.of("DELETED","REMOVED").contains(p.status()))content.add(row(button("View details",()->detail(p.id()))));
        if(own&&"ACTIVE".equals(p.status())){content.add(row(button("Edit",()->editProduct(p)),button("Add photos",()->addPhotos(p)),danger("Remove",()->confirm("Remove this listing?",()->{svc.deleteProduct(email,p.id());refresh();}))));}
        card.add(content); return card;
    }
    private void detail(long id){
        Product p=svc.product(email,id);Dialog d=dialog(p.title());
        Div gallery=new Div();gallery.addClassName("detail-gallery");for(String url:svc.gallery(email,id)){Image img=new Image(url,p.title());img.addClassName("detail-image");gallery.add(img);}d.add(gallery);
        d.add(row(badge(p.category()),badge(p.condition()),badge(p.status())),new Paragraph(p.description()),new Paragraph("Looking for: "+p.preference()),muted("Check actual item condition before completing the exchange."),
             muted("Estimated value: "+(p.estimatedValue()==null?"Not stated":"৳"+p.estimatedValue())+" · No cash payments."),
             new Paragraph("Listed by "+p.ownerName()+" · "+p.location()),button("View owner profile",()->person(p.ownerId())));
        if(p.ownerId()!=me.id()&&"ACTIVE".equals(p.status())){d.add(row(primary("Make an offer",()->{d.close();offerEditor(p,null);}),button("Report listing",()->report("PRODUCT",p.id())),button("Block user",()->confirm("Block this user?",()->{svc.block(email,p.ownerId());d.close();refresh();}))));}
        d.open();
    }
    private void person(long id){Profile p=svc.profileById(email,id);Dialog d=dialog(p.name());d.add(new Paragraph(p.location()),new Paragraph(text(p.bio())),badge(p.completed()+" completed exchanges · "+(p.rating()==0?"No reviews yet":String.format(Locale.ROOT,"%.1f",p.rating())+"/5")));for(Review r:svc.reviews(email,id))d.add(panel(new H4(r.reviewerName()+" · "+r.rating()+"/5"),new Paragraph(r.feedback()),muted(r.createdAt()),button("Report review",()->report("REVIEW",r.id()))));if(!text(p.contact()).isBlank())d.add(new Paragraph("Shared contact: "+p.contact()));if(id!=me.id())d.add(button("Report user",()->report("USER",id)),button("Block user",()->confirm("Block this user?",()->{svc.block(email,id);d.close();refresh();})));d.open();}
    private void items(){heading("My items","Manage your available, reserved and exchanged products.");body.add(primary("List an item",()->editProduct(null)));Div g=grid();body.add(g);List<Product> list=svc.myProducts(email);if(list.isEmpty())empty(g,"No listings yet. Add something you would like to swap.");else list.forEach(p->g.add(productCard(p,true)));}
    private Dialog dialog(String title){Dialog d=new Dialog();d.setHeaderTitle(title);d.setWidth("min(720px, 94vw)");d.setMaxHeight("92vh");d.getFooter().add(button("Close",d::close));return d;}
    private void confirm(String title,Runnable action){Dialog d=dialog(title);d.add(new Paragraph("Please confirm before proceeding."));d.getFooter().add(danger("Confirm",()->{action.run();d.close();}));d.open();}
    private void editProduct(Product p){
        Dialog d=dialog(p==null?"List an item":"Edit item");TextField title=new TextField("Title");ComboBox<String> cat=options("Category",CATEGORIES),cond=options("Condition",CONDITIONS);TextArea desc=new TextArea("Description and condition details"),want=new TextArea("Looking for");BigDecimalField val=new BigDecimalField("Estimated value (BDT, optional)");
        if(p!=null){title.setValue(text(p.title()));cat.setValue(p.category());cond.setValue(p.condition());desc.setValue(text(p.description()));want.setValue(text(p.preference()));if(p.estimatedValue()!=null)val.setValue(p.estimatedValue());}
        byte[][] data={null};
        Upload upload=new Upload(UploadHandler.inMemory((metadata,bytes)->data[0]=bytes).validateMetadata(event->{if(event.getFileSize()<=0||event.getFileSize()>5L*1024*1024)event.reject("A photo must be between 1 byte and 5 MB");}));upload.setAcceptedFileTypes("image/jpeg","image/png");upload.setMaxFiles(1);upload.setMaxFileSize(5*1024*1024);
        upload.addFileRejectedListener(e->Notification.show(e.getErrorMessage()));upload.getElement().addEventListener("file-remove",e->data[0]=null);
        Checkbox policy=new Checkbox("I own this item, describe its condition honestly, and agree not to list prohibited items.");policy.setWidthFull();VerticalLayout form=new VerticalLayout(title,cat,cond,desc,want,val,muted("Show the actual item, including wear or damage. JPG or PNG, up to 5 MB. No weapons, drugs, stolen items, counterfeit goods, hazardous materials, or illegal items."),upload,policy);form.setPadding(false);form.setAlignItems(Alignment.STRETCH);d.add(form);
        d.getFooter().add(primary("Save listing",()->{if(!policy.getValue())throw new IllegalArgumentException("Please acknowledge the safe listing rules.");if(p==null)svc.createProduct(email,title.getValue(),value(cat),desc.getValue(),value(cond),val.getValue(),want.getValue(),data[0]);else svc.updateProduct(email,p.id(),title.getValue(),value(cat),desc.getValue(),value(cond),val.getValue(),want.getValue(),data[0]);d.close();show("My items");}));d.open();
    }
    private List<Product> eligible(List<Product> all){return all.stream().filter(p->"ACTIVE".equals(p.status())||"AVAILABLE".equals(p.status())).toList();}
    private void addPhotos(Product p){
        Dialog d=dialog("Add item photos");Span count=new Span();Div previews=new Div();previews.addClassName("detail-gallery");
        Runnable render=()->{List<String> urls=svc.gallery(email,p.id());count.setText(urls.size()+" of 5 photos");previews.removeAll();for(String url:urls){Image i=new Image(url,p.title());i.addClassName("detail-image");previews.add(i);}};
        Upload upload=new Upload(UploadHandler.inMemory((metadata,bytes)->run(()->{svc.addPhoto(email,p.id(),bytes);render.run();Notification.show("Photo added. Remove the completed upload from the list to add another.");})).validateMetadata(event->{if(event.getFileSize()<=0||event.getFileSize()>5L*1024*1024)event.reject("A photo must be between 1 byte and 5 MB");}));upload.setAcceptedFileTypes("image/jpeg","image/png");upload.setMaxFileSize(5*1024*1024);upload.setMaxFiles(1);
        upload.addFileRejectedListener(e->Notification.show(e.getErrorMessage()));d.add(count,muted("Add clear photos of the product from different angles. JPG or PNG, up to 5 MB."),upload,previews);render.run();d.open();
    }
    private void offerEditor(Product target,Offer original){
        Dialog d=dialog(original==null?"Make an exchange offer":"Counter offer");List<Product> mine=new ArrayList<>(eligible(svc.myProducts(email)));
        List<Product> theirs=new ArrayList<>();
        if(original==null){theirs.add(target);}else{long other=original.senderId()==me.id()?original.receiverId():original.senderId();theirs.addAll(svc.browse(email,"","","","").stream().filter(p->p.ownerId()==other).toList());
            Revision last=original.revisions().get(original.revisions().size()-1);
            for(Product p:java.util.stream.Stream.concat(last.offered().stream(),last.requested().stream()).toList()){List<Product> list=p.ownerId()==me.id()?mine:theirs;if(list.stream().noneMatch(x->x.id()==p.id()))list.add(p);}}
        com.vaadin.flow.component.checkbox.CheckboxGroup<Product> own=new com.vaadin.flow.component.checkbox.CheckboxGroup<>();own.setLabel("You give · select one or more");own.setItems(mine);own.setItemLabelGenerator(Product::title);
        com.vaadin.flow.component.checkbox.CheckboxGroup<Product> requested=new com.vaadin.flow.component.checkbox.CheckboxGroup<>();requested.setLabel("You receive");requested.setItems(theirs);requested.setItemLabelGenerator(Product::title);
        if(original==null){requested.setValue(Set.of(target));requested.setReadOnly(true);}
        TextArea msg=new TextArea("Optional message");msg.setWidthFull();d.add(muted("Both parties choose the combination. No forced value equality."),row(panel(own),panel(requested)),msg);
        d.getFooter().add(primary("Send offer",()->{List<Long> a=own.getValue().stream().map(Product::id).toList(),b=requested.getValue().stream().map(Product::id).toList();if(original==null)svc.createOffer(email,target.id(),a,msg.getValue());else svc.counter(email,original.id(),original.revisions().get(original.revisions().size()-1).id(),a,b,msg.getValue());d.close();show("Offers");}));d.open();
    }
    private String names(List<Product> ps){return ps.stream().map(Product::title).reduce((a,b)->a+", "+b).orElse("—");}
    private void offers(){heading("Offers","Every negotiation revision is recorded. Review both sides before accepting.");List<Offer> list=svc.offers(email);if(list.isEmpty())empty(body,"No offers yet.");for(Offer o:list){Div box=panel(new H3("Offer #"+o.id()),badge(o.status()));for(Revision r:o.revisions()){boolean fromMe=r.senderId()==me.id();box.add(panel(muted(r.createdAt()+" · "+(fromMe?"You":"Other participant")),new Paragraph((fromMe?"You give: ":"You receive: ")+names(r.offered())),new Paragraph((fromMe?"You receive: ":"You give: ")+names(r.requested())),new Paragraph(text(r.message()))));}
        Revision last=o.revisions().get(o.revisions().size()-1);if(Set.of("PENDING","COUNTERED","OPEN","ACTIVE").contains(o.status())){if(last.senderId()!=me.id())box.add(row(primary("Accept",()->{svc.decide(email,o.id(),last.id(),"ACCEPT");show("Exchanges");}),button("Reject",()->{svc.decide(email,o.id(),last.id(),"REJECT");refresh();}),button("Counter offer",()->offerEditor(null,o))));box.add(danger("Cancel",()->confirm("Cancel this offer?",()->{svc.decide(email,o.id(),last.id(),"CANCEL");refresh();})));}body.add(box);}}
    private void exchanges(){heading("Exchanges","Confirm the handover only after receiving the agreed items.");List<Exchange> list=svc.exchanges(email);if(list.isEmpty())empty(body,"Accepted offers appear here.");for(Exchange x:list){boolean sender=x.senderId()==me.id();Div card=panel(new H3("Exchange #"+x.id()),badge(x.status()),new Paragraph("You give: "+names(sender?x.offered():x.requested())),new Paragraph("You receive: "+names(sender?x.requested():x.offered())),new Paragraph("Your confirmation: "+((sender?x.senderConfirmed():x.receiverConfirmed())?"Confirmed":"Pending")+" · Partner: "+((sender?x.receiverConfirmed():x.senderConfirmed())?"Confirmed":"Pending")));
        if("COMPLETED".equals(x.status())){card.add(primary("Leave a review",()->review(x.id())),button("View conversation",()->messages(x.id())));}else if("PENDING_HANDOVER".equals(x.status())){card.add(button("Partner profile",()->person(sender?x.receiverId():x.senderId())));TextArea plan=new TextArea("Handover plan");plan.setWidthFull();plan.setValue(text(x.plan()));if(x.senderConfirmed()||x.receiverConfirmed())plan.setReadOnly(true);card.add(muted("Meet in a public place. Inspect goods before handover. Avoid sharing exact home addresses and personal documents."),plan,row((x.senderConfirmed()||x.receiverConfirmed())?badge("Plan locked"):button("Update plan",()->{svc.handoverPlan(email,x.id(),x.plan(),plan.getValue());refresh();}),button("Messages",()->messages(x.id())),(sender?x.senderConfirmed():x.receiverConfirmed())?badge("You confirmed"):primary("Confirm handover",()->confirm("Have you received and handed over all agreed items?",()->{svc.confirm(email,x.id(),x.plan());refresh();})),danger("Cancel exchange",()->confirm("Cancel this exchange?",()->{svc.cancelExchange(email,x.id());refresh();}))));}
        if("DISPUTED".equals(x.status()))card.add(muted("This exchange is paused for administrator review."));card.add(button("Report a problem",()->report("EXCHANGE",x.id())));body.add(card);}}
    private void messages(long id){Dialog d=dialog("Exchange conversation");Div history=new Div();for(Message m:svc.messages(email,id))history.add(panel(new Span(m.senderName()),new Paragraph(m.text()),muted(m.createdAt())));TextArea text=new TextArea("Message");text.setWidthFull();d.add(history);if("PENDING_HANDOVER".equals(svc.exchange(email,id).status()))d.add(text,primary("Send",()->{svc.sendMessage(email,id,text.getValue());d.close();messages(id);}));d.open();}
    private void review(long id){Dialog d=dialog("Review your exchange partner");Select<Integer> score=new Select<>();score.setLabel("Rating");score.setItems(1,2,3,4,5);score.setValue(5);TextArea feedback=new TextArea("Feedback");feedback.setWidthFull();d.add(score,feedback);d.getFooter().add(primary("Submit review",()->{svc.review(email,id,score.getValue(),feedback.getValue());d.close();refresh();}));d.open();}
    private void report(String kind,long id){Dialog d=dialog("Report "+kind.toLowerCase(Locale.ROOT));TextArea reason=new TextArea("What happened?");reason.setWidthFull();d.add(reason,muted("Your report will be reviewed by moderators."));d.getFooter().add(primary("Submit report",()->{svc.report(email,kind,id,reason.getValue());d.close();Notification.show("Report submitted.");}));d.open();}
    private void notices(){heading("Notifications","Your offers and exchanges, all in one place.");List<Notice> list=svc.notifications(email);if(list.isEmpty())empty(body,"Nothing new yet.");for(Notice n:list){Div card=panel(badge(n.read()?"Read":"New"),new Paragraph(n.text()),muted(n.createdAt()));if(!n.read())card.add(button("Mark read",()->{svc.readNotice(email,n.id());refresh();}));body.add(card);}}
    private void profile(){Profile p=svc.profile(email);heading("Your profile","Choose what you share. Keep precise addresses private.");TextField name=new TextField("Name"),location=new TextField("General location"),contact=new TextField("Contact details (optional)");TextArea bio=new TextArea("About you");Checkbox share=new Checkbox("Consent to sharing my contact details where needed");name.setValue(text(p.name()));location.setValue(text(p.location()));contact.setValue(text(p.contact()));bio.setValue(text(p.bio()));share.setValue(p.shareContact());VerticalLayout form=new VerticalLayout(name,location,bio,contact,share,primary("Save profile",()->{svc.updateProfile(email,name.getValue(),location.getValue(),bio.getValue(),contact.getValue(),share.getValue());refresh();}));form.setAlignItems(Alignment.STRETCH);body.add(panel(badge(p.completed()+" successful swaps"),badge(String.format(Locale.ROOT,"%.1f/5",p.rating())),form));body.add(new H2("Blocked accounts"));for(Profile b:svc.blocked(email))body.add(panel(new Span(b.name()),button("Unblock",()->{svc.unblock(email,b.id());refresh();})));body.add(new H2("Reviews"));for(Review r:svc.reviews(email,p.id()))body.add(panel(new H4(r.reviewerName()+" · "+r.rating()+"/5"),new Paragraph(r.feedback()),muted(r.createdAt()),button("Report review",()->report("REVIEW",r.id()))));}
    private void admin(){heading("Moderation","Review reports and enforce safe marketplace participation.");for(Report r:svc.reports(email)){TextArea note=new TextArea("Moderator note");note.setValue(text(r.note()));Div box=panel(new H3(r.kind()+" #"+r.targetId()),badge(r.status()),new Paragraph(r.reason()),button("Review evidence",()->adminEvidence(r.id())),note,row(button("Resolve",()->{svc.moderate(email,r.id(),"RESOLVE",note.getValue());refresh();}),button("Dismiss",()->{svc.moderate(email,r.id(),"DISMISS",note.getValue());refresh();})));if("OPEN".equals(r.status())){if(Set.of("PRODUCT","LISTING").contains(r.kind()))box.add(danger("Remove listing",()->confirm("Remove reported listing?",()->{svc.moderate(email,r.id(),"REMOVE_LISTING",note.getValue());refresh();})));if("USER".equals(r.kind()))box.add(danger("Suspend reported user",()->confirm("Suspend reported user?",()->{svc.moderate(email,r.id(),"SUSPEND_USER",note.getValue());refresh();})));if("REVIEW".equals(r.kind()))box.add(button("Hide review",()->{svc.moderate(email,r.id(),"HIDE_REVIEW",note.getValue());refresh();}));if("EXCHANGE".equals(r.kind()))box.add(row(button("Resume exchange",()->{svc.moderate(email,r.id(),"RESUME_EXCHANGE",note.getValue());refresh();}),danger("Cancel disputed exchange",()->confirm("Cancel exchange?",()->{svc.moderate(email,r.id(),"CANCEL_EXCHANGE",note.getValue());refresh();}))));}body.add(box);}
        body.add(new H2("Accounts"));for(Profile p:svc.users(email)){Div box=panel(new Span(p.name()),badge(p.role()),badge(p.status()));if(p.id()!=me.id())box.add(danger("SUSPENDED".equals(p.status())?"Restore account":"Suspend account",()->confirm("Change account status?",()->{svc.suspend(email,p.id(),!"SUSPENDED".equals(p.status()));refresh();})));body.add(box);}}
    private void adminEvidence(long id){
        AdminReportDetail evidence=svc.reportDetail(email,id);
        Dialog d=dialog("Report #"+id+" · evidence");
        d.add(new Paragraph(evidence.report().reason()),muted("Reported "+evidence.report().createdAt()));
        if(evidence.product()!=null){Product p=evidence.product();Div box=panel(new H3(p.title()),badge(p.status()),new Paragraph(p.description()),muted(p.ownerName()+" · "+p.location()));if(!text(p.imageUrl()).isBlank()){Image img=new Image(p.imageUrl(),p.title());img.addClassName("detail-image");box.add(img);}d.add(box);}
        if(evidence.user()!=null){Profile p=evidence.user();d.add(panel(new H3(p.name()),badge(p.status()),badge(p.role()),muted(p.location()),new Paragraph(p.bio()),new Paragraph(p.completed()+" completed swaps")));}
        if(evidence.exchange()!=null){Exchange x=evidence.exchange();d.add(panel(new H3("Exchange #"+x.id()),badge(x.status()),new Paragraph("Original sender gives: "+names(x.offered())),new Paragraph("Original receiver gives: "+names(x.requested())),new Paragraph("Handover plan: "+x.plan()),muted("Sender confirmed: "+x.senderConfirmed()+" · Receiver confirmed: "+x.receiverConfirmed())));}
        if(evidence.offer()!=null){Offer o=evidence.offer();Div history=panel(new H3("Negotiation history"));for(Revision r:o.revisions()){history.add(panel(muted(r.createdAt()+" · Account #"+r.senderId()),new Paragraph("Offers: "+names(r.offered())),new Paragraph("Requests: "+names(r.requested())),new Paragraph(r.message())));}d.add(history);}
        if(evidence.review()!=null){Review r=evidence.review();d.add(panel(new H3(r.reviewerName()+" · "+r.rating()+"/5"),new Paragraph(r.feedback()),muted(r.createdAt())));}
        d.open();
    }

}
