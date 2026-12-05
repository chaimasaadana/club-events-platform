package tn.tp.dev.registration;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Les en-tetes X-User-* sont poses par la gateway apres validation du JWT. */
public final class Roles {

    private Roles() {
    }

    public static void require(String actualRole, String... allowed) {
        for (String r : allowed) {
            if (r.equals(actualRole)) {
                return;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse : role insuffisant");
    }
}
