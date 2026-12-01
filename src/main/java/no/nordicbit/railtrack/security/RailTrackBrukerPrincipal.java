package no.nordicbit.railtrack.security;

import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerMedHash;
import no.nordicbit.railtrack.domain.Rolle;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class RailTrackBrukerPrincipal implements UserDetails {

    private final long id;
    private final String navn;
    private final String epost;
    private final String passordHash;
    private final Rolle rolle;
    private final boolean aktiv;

    public RailTrackBrukerPrincipal(BrukerMedHash bruker) {
        this.id = bruker.id();
        this.navn = bruker.navn();
        this.epost = bruker.epost();
        this.passordHash = bruker.passordHash();
        this.rolle = bruker.rolle();
        this.aktiv = bruker.aktiv();
    }

    public long id() { return id; }
    public String navn() { return navn; }
    public String epost() { return epost; }
    public Rolle rolle() { return rolle; }

    public BrukerInfo tilBrukerInfo() {
        return new BrukerInfo(id, navn, epost, rolle);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rolle.name()));
    }

    @Override
    public String getPassword() {
        return passordHash;
    }

    @Override
    public String getUsername() {
        return epost;
    }

    @Override
    public boolean isEnabled() {
        return aktiv;
    }
}
