package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.felles.DomeneUnntak;
import no.nordicbit.railtrack.vedlegg.VedleggFil;
import no.nordicbit.railtrack.vedlegg.VedleggInfo;
import no.nordicbit.railtrack.vedlegg.VedleggTjeneste;
import no.nordicbit.railtrack.web.SecurityHelper;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Gjenbrukbar UI-komponent for bilder og PDF-dokumenter på et avvik (END-01).
 */
public class VedleggPanel extends Div {

    public VedleggPanel(
            long avvikId,
            List<VedleggInfo> vedlegg,
            boolean kanLasteOpp,
            BrukerInfo aktor,
            VedleggTjeneste vedleggTjeneste,
            Runnable vedOpplasting) {
        addClassName("rt-card");
        setWidthFull();
        getStyle().set("padding", "0.9rem");

        H3 overskrift = new H3("Bilder og dokumenter (" + vedlegg.size() + ")");
        overskrift.getStyle().set("margin", "0 0 0.55rem 0").set("font-size", "0.95rem").set("color", "#142B49");
        add(overskrift);

        if (vedlegg.isEmpty()) {
            Paragraph ingen = new Paragraph("Ingen bilder eller PDF-dokumenter lastet opp ennå.");
            ingen.getStyle().set("color", "#465466").set("font-size", "0.86rem").set("margin", "0 0 0.5rem 0");
            add(ingen);
        } else {
            FlexLayout rutenett = new FlexLayout();
            rutenett.setFlexWrap(FlexLayout.FlexWrap.WRAP);
            rutenett.getStyle().set("gap", "0.6rem").set("margin-bottom", "0.65rem");

            for (VedleggInfo v : vedlegg) {
                String url = "/api/avvik/" + avvikId + "/vedlegg/" + v.id();
                Anchor lenke = new Anchor(url, "");
                lenke.setTarget("_blank");
                lenke.getElement().setAttribute("rel", "noopener noreferrer");
                lenke.getStyle()
                        .set("display", "flex")
                        .set("flex-direction", "column")
                        .set("width", "155px")
                        .set("padding", "0.45rem")
                        .set("border", "1px solid #D5DCE4")
                        .set("border-radius", "8px")
                        .set("background", "#F8FAFC")
                        .set("text-decoration", "none")
                        .set("color", "#142B49");

                if (v.erBilde()) {
                    Image img = new Image(url, v.filnavn());
                    img.getStyle()
                            .set("width", "100%")
                            .set("height", "82px")
                            .set("object-fit", "cover")
                            .set("border-radius", "6px");
                    lenke.add(img);
                } else {
                    Div pdfBoks = new Div(new Span("PDF-dokument"));
                    pdfBoks.getStyle()
                            .set("height", "82px")
                            .set("border-radius", "6px")
                            .set("background", "#142B49")
                            .set("color", "#FFFFFF")
                            .set("display", "flex")
                            .set("align-items", "center")
                            .set("justify-content", "center")
                            .set("font-weight", "700")
                            .set("font-size", "0.84rem");
                    lenke.add(pdfBoks);
                }

                Span navn = new Span(v.filnavn());
                navn.getStyle().set("font-size", "0.8rem").set("font-weight", "600").set("margin-top", "0.3rem").set("word-break", "break-word");
                Span meta = new Span(SecurityHelper.formaterBytes(v.storrelseBytes()) + " · " + v.opplastetAvNavn());
                meta.getStyle().set("font-size", "0.72rem").set("color", "#465466");
                lenke.add(navn, meta);
                rutenett.add(lenke);
            }
            add(rutenett);
        }

        if (kanLasteOpp) {
            AtomicReference<String> sisteFeil = new AtomicReference<>();
            Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
                try {
                    vedleggTjeneste.lastOpp(aktor, avvikId, metadata.fileName(), metadata.contentType(), bytes);
                    sisteFeil.set(null);
                } catch (DomeneUnntak ex) {
                    sisteFeil.set(ex.getMessage());
                }
            }));
            upload.setAcceptedMimeTypes("image/jpeg", "image/png", "image/webp", "application/pdf");
            upload.setAcceptedFileExtensions(".jpg", ".jpeg", ".png", ".webp", ".pdf");
            upload.setMaxFileSize(VedleggFil.MAKS_BYTES);
            upload.setMaxFiles(1);
            upload.setUploadButton(new Button("Last opp bilde / PDF"));
            upload.setDropLabel(new Span("Slipp JPG, PNG, WebP eller PDF (maks 5 MB)"));
            upload.addFileRejectedListener(ev -> {
                Notification n = Notification.show("Fil avvist: " + ev.getErrorMessage(), 4500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            });
            upload.addAllFinishedListener(ev -> {
                String feil = sisteFeil.getAndSet(null);
                if (feil != null) {
                    Notification n = Notification.show(feil, 4500, Notification.Position.TOP_END);
                    n.addThemeVariants(NotificationVariant.LUMO_ERROR);
                } else {
                    Notification n = Notification.show("Vedlegg ble lastet opp.", 3000, Notification.Position.TOP_END);
                    n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    vedOpplasting.run();
                }
            });
            add(upload);
        }
    }
}
