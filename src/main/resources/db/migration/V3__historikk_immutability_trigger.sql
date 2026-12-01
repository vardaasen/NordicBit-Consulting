-- Håndhever ekte uforanderlighet på avvik_historikk direkte i PostgreSQL (FR-7 / Checkpoint 3)

CREATE OR REPLACE FUNCTION blokker_endring_i_avvik_historikk()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'avvik_historikk er uforanderlig og kan ikke oppdateres eller slettes';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_avvik_historikk_uforanderlig
    BEFORE UPDATE OR DELETE ON avvik_historikk
    FOR EACH ROW
    EXECUTE FUNCTION blokker_endring_i_avvik_historikk();
