package htw.berlin.webtech.urlaubsplaner;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.ColumnDefault;
import jakarta.persistence.Embedded;

@Entity
public class Travelling {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ziel;
    private String startDatum;
    private String endDatum;
    private boolean status;
    // E-Mail der Person aus Okta
    private String owner;
    // Name der Person aus Okta, nur für die Anzeige
    private String ownerName;

    // true: alle sehen die Reise, false: nur der Besitzer.
    // Der Standardwert in der Datenbank macht bestehende Reisen privat.
    @ColumnDefault("false")
    private boolean oeffentlich;
    // null, solange die Reise nicht bewertet wurde
    @Embedded
    private Bewertung bewertung;

    public Travelling() {}

    public Travelling(String ziel, String startDatum, String endDatum, boolean status, String owner) {
        this.ziel = ziel;
        this.startDatum = startDatum;
        this.endDatum = endDatum;
        this.status = status;
        this.owner = owner;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getZiel() {
        return ziel;
    }

    public void setZiel(String ziel) {
        this.ziel = ziel;
    }

    public String getStartDatum() {
        return startDatum;
    }

    public void setStartDatum(String startDatum) {
        this.startDatum = startDatum;
    }

    public String getEndDatum() {
        return endDatum;
    }

    public void setEndDatum(String endDatum) {
        this.endDatum = endDatum;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getOwner() { return owner; }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getOwnerName() { return ownerName; }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public boolean isOeffentlich() {
        return oeffentlich;
    }

    public void setOeffentlich(boolean oeffentlich) {
        this.oeffentlich = oeffentlich;
    }

    public Bewertung getBewertung() { return bewertung; }

    public void setBewertung(Bewertung bewertung) {
        this.bewertung = bewertung;
    }
}

