package bd.hatbodol.security;
import bd.hatbodol.core.MarketplaceService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import java.util.Locale;
@Configuration
public class AccountSecurity {
 @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean public UserDetailsService userDetailsService(JdbcTemplate j){return email->j.query("SELECT email,password_hash,role,status FROM accounts WHERE email=?",(r,i)->User.withUsername(r.getString("email")).password(r.getString("password_hash")).roles(r.getString("role")).disabled(!r.getString("status").equals("ACTIVE")).build(),email.toLowerCase(Locale.ROOT).strip()).stream().findFirst().orElseThrow(()->new UsernameNotFoundException("Invalid account"));}
 @Bean public ApplicationRunner adminBootstrap(MarketplaceService service,@Value("${HATBODOL_ADMIN_EMAIL:}")String email,@Value("${HATBODOL_ADMIN_PASSWORD:}")String password){return args->service.ensureAdmin(email,password);}
}
