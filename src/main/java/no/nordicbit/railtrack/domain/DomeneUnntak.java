package no.nordicbit.railtrack.domain;

public sealed abstract class DomeneUnntak extends RuntimeException
        permits DomeneUnntak.IkkeFunnetException,
                DomeneUnntak.ValideringsException,
                DomeneUnntak.TilgangNektetException {

    protected DomeneUnntak(String message) {
        super(message);
    }

    public static final class IkkeFunnetException extends DomeneUnntak {
        public IkkeFunnetException(String message) {
            super(message);
        }
    }

    public static final class ValideringsException extends DomeneUnntak {
        public ValideringsException(String message) {
            super(message);
        }
    }

    public static final class TilgangNektetException extends DomeneUnntak {
        public TilgangNektetException(String message) {
            super(message);
        }
    }
}
