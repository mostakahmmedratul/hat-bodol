package bd.hatbodol.ui;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Sign in | Hat-bodol")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final LoginForm login = new LoginForm();
    public LoginView() {
        addClassName("auth-page"); setSizeFull(); setAlignItems(Alignment.CENTER); setJustifyContentMode(JustifyContentMode.CENTER);
        H1 title=new H1("Hat-bodol."); title.addClassName("brand");
        Paragraph tagline=new Paragraph("What you have can be what someone else needs.");
        login.setAction("login"); login.setForgotPasswordButtonVisible(false);
        add(title,tagline,login,new RouterLink("Create your account", RegisterView.class));
    }
    @Override public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) login.setError(true);
    }
}
