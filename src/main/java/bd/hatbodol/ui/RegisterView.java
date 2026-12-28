package bd.hatbodol.ui;
import bd.hatbodol.core.MarketplaceService;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("register")
@PageTitle("Join | Hat-bodol")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {
    public RegisterView(MarketplaceService service) {
        addClassName("auth-page"); setSizeFull(); setAlignItems(Alignment.CENTER); setJustifyContentMode(JustifyContentMode.CENTER);
        H1 title=new H1("Make a new connection."); title.addClassName("brand");
        EmailField email=new EmailField("Email");
        TextField name=new TextField("Display name"), area=new TextField("General location");
        PasswordField pass=new PasswordField("Password"); pass.setHelperText("At least 10 characters recommended.");
        Button register=new Button("Create account", e -> {
            try { service.register(email.getValue(),pass.getValue(),name.getValue(),area.getValue());
                Notification.show("Account created. Sign in to begin."); getUI().ifPresent(ui->ui.navigate(LoginView.class));
            } catch(RuntimeException ex) { Notification.show("Could not create account. "+ safe(ex),5000,Notification.Position.MIDDLE); }
        }); register.addThemeVariants(ButtonVariant.PRIMARY);
        VerticalLayout form=new VerticalLayout(name,email,area,pass,register,new RouterLink("Already registered? Sign in", LoginView.class)); form.setMaxWidth("440px"); form.setAlignItems(Alignment.STRETCH); form.addClassName("panel");
        add(title,new Paragraph("Exchange useful things. Meet people in your community."),form);
    }
    static String safe(RuntimeException e){if(e instanceof org.springframework.web.server.ResponseStatusException status && status.getReason()!=null)return status.getReason();return e instanceof IllegalArgumentException || e instanceof IllegalStateException ? e.getMessage() : "Please check the details and try again.";}
}
