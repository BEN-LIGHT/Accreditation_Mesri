package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TypeDocumentTest {

    @Test
    void equals_sameReference_returnsTrue() {
        TypeDocument typeDocument = new TypeDocument();
        typeDocument.setIdTypeDocument(1L);

        assertThat(typeDocument.equals(typeDocument)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        TypeDocument typeDocument = new TypeDocument();
        typeDocument.setIdTypeDocument(1L);

        assertThat(typeDocument.equals(null)).isFalse();
        assertThat(typeDocument.equals("not a TypeDocument")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        TypeDocument typeDocument1 = new TypeDocument();
        typeDocument1.setIdTypeDocument(10L);
        TypeDocument typeDocument2 = new TypeDocument();
        typeDocument2.setIdTypeDocument(10L);

        assertThat(typeDocument1).isEqualTo(typeDocument2);
        assertThat(typeDocument2).isEqualTo(typeDocument1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        TypeDocument typeDocument1 = new TypeDocument();
        typeDocument1.setIdTypeDocument(10L);
        TypeDocument typeDocument2 = new TypeDocument();
        typeDocument2.setIdTypeDocument(20L);

        assertThat(typeDocument1).isNotEqualTo(typeDocument2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        TypeDocument typeDocument1 = new TypeDocument();
        TypeDocument typeDocument2 = new TypeDocument();
        typeDocument2.setIdTypeDocument(5L);

        assertThat(typeDocument1.equals(typeDocument2)).isFalse();
        assertThat(typeDocument1.equals(new TypeDocument())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        TypeDocument typeDocument1 = new TypeDocument();
        typeDocument1.setIdTypeDocument(1L);
        TypeDocument typeDocument2 = new TypeDocument();
        typeDocument2.setIdTypeDocument(2L);

        assertThat(typeDocument1.hashCode()).isEqualTo(typeDocument2.hashCode());
        assertThat(typeDocument1.hashCode()).isEqualTo(TypeDocument.class.hashCode());
    }
}
