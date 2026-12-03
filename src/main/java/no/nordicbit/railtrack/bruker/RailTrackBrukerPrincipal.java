package no.nordicbit.railtrack.bruker;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class RailTrackBrukerPrincipal implements UserDetails {

    private final BrukerMedHash bruker;

    public RailTrackBrukerPrincipal(BrukerMedHash bruker) {
        this.bruker = bruker;
    }

    public BrukerInfo tilBrukerInfo() {
        return bruker.utenHash();
    }

    public Rolle rolle() {
        return bruker.rolle();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + bruker.rolle().name()));
    }

    @Override
    public String getPassword() {
        return bruker.passordHash();
    }

    @Override
    public String getUsername() {
        return bruker.epost();
    }

    @Override
    public boolean isEnabled() {
        return bruker.aktiv();
    }
}
