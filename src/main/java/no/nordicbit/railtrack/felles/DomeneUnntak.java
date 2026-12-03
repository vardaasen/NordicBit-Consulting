package no.nordicbit.railtrack.felles;

/**
 * Sealed hierarki av domeneunntak for eksplisitt og sikker feilhåndtering uten stacktrace-lekkasje.
 */
public sealed abstract class DomeneUnntak extends RuntimeException
        permits DomeneUnntak.ValideringsException,
                DomeneUnntak.TilgangNektetException,
                DomeneUnntak.IkkeFunnetException {

    protected DomeneUnntak(String melding) {
        super(melding);
    }

    public static final class ValideringsException extends DomeneUnntak {
        public ValideringsException(String melding) {
            super(melding);
        }
    }

    public static final class TilgangNektetException extends DomeneUnntak {
        public TilgangNektetException(String melding) {
            super(melding);
        }
    }

    public static final class IkkeFunnetException extends DomeneUnntak {
        public IkkeFunnetException(String melding) {
            super(melding);
        }
    }
}
