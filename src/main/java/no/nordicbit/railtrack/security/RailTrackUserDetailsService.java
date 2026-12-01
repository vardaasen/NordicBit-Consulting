package no.nordicbit.railtrack.security;

import no.nordicbit.railtrack.repository.BrukerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RailTrackUserDetailsService implements UserDetailsService {

    private final BrukerRepository brukerRepository;

    public RailTrackUserDetailsService(BrukerRepository brukerRepository) {
        this.brukerRepository = brukerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String epost) throws UsernameNotFoundException {
        return brukerRepository.finnMedEpost(epost)
                .map(RailTrackBrukerPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Ukjent bruker: " + epost));
    }
}
