package no.nordicbit.railtrack.inspeksjon;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record Inspeksjonsoppdrag(
        long id,
        long komponentId,
        String komponentKode,
        String komponentNavn,
        long omradeId,
        String omradeNavn,
        long kategoriId,
        String kategoriNavn,
        String sted,
        long tildeltTilId,
        String tildeltTilNavn,
        long opprettetAvId,
        String opprettetAvNavn,
        String tittel,
        String beskrivelse,
        InspeksjonStatus status,
        LocalDate planlagtDato,
        OffsetDateTime opprettetTid,
        long antallAvvik
) {}
