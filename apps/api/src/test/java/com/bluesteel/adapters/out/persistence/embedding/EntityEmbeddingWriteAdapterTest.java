package com.bluesteel.adapters.out.persistence.embedding;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.bluesteel.application.model.embedding.EntityEmbeddingRow;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

@DisplayName("EntityEmbeddingWriteAdapter (dimension validation)")
class EntityEmbeddingWriteAdapterTest {

  @Test
  @DisplayName("should reject an embedding vector whose length differs from configured dimension")
  void insert_wrongDimension_throwsWithoutQueryingDatabase() {
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    EntityEmbeddingWriteAdapter adapter = new EntityEmbeddingWriteAdapter(jdbcTemplate, 1536);
    EntityEmbeddingRow row =
        new EntityEmbeddingRow(
            "actor",
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            new float[1024],
            "hash");

    assertThatThrownBy(() -> adapter.insert(row))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("1024")
        .hasMessageContaining("1536");
    verifyNoInteractions(jdbcTemplate);
  }

  @Test
  @DisplayName("should reject a null embedding vector before querying the database")
  void insert_nullVector_throwsWithoutQueryingDatabase() {
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    EntityEmbeddingWriteAdapter adapter = new EntityEmbeddingWriteAdapter(jdbcTemplate, 1536);
    EntityEmbeddingRow row =
        new EntityEmbeddingRow(
            "actor", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null, "hash");

    assertThatThrownBy(() -> adapter.insert(row)).isInstanceOf(IllegalArgumentException.class);
    verifyNoInteractions(jdbcTemplate);
  }

  @Test
  @DisplayName("should proceed to insert when vector length matches configured dimension")
  void insert_matchingDimension_executesInsert() {
    JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    EntityEmbeddingWriteAdapter adapter = new EntityEmbeddingWriteAdapter(jdbcTemplate, 4);
    EntityEmbeddingRow row =
        new EntityEmbeddingRow(
            "actor", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), new float[4], "hash");

    assertThatCode(() -> adapter.insert(row)).doesNotThrowAnyException();
  }
}
