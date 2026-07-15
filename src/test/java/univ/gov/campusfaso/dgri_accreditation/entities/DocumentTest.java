package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Document document = new Document();
        document.setIdDocument(1L);

        assertThat(document.equals(document)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Document document = new Document();
        document.setIdDocument(1L);

        assertThat(document.equals(null)).isFalse();
        assertThat(document.equals("not a Document")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Document document1 = new Document();
        document1.setIdDocument(10L);
        Document document2 = new Document();
        document2.setIdDocument(10L);

        assertThat(document1).isEqualTo(document2);
        assertThat(document2).isEqualTo(document1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Document document1 = new Document();
        document1.setIdDocument(10L);
        Document document2 = new Document();
        document2.setIdDocument(20L);

        assertThat(document1).isNotEqualTo(document2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Document document1 = new Document();
        Document document2 = new Document();
        document2.setIdDocument(5L);

        assertThat(document1.equals(document2)).isFalse();
        assertThat(document1.equals(new Document())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Document document1 = new Document();
        document1.setIdDocument(1L);
        Document document2 = new Document();
        document2.setIdDocument(2L);

        assertThat(document1.hashCode()).isEqualTo(document2.hashCode());
        assertThat(document1.hashCode()).isEqualTo(Document.class.hashCode());
    }
}
