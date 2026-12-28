package com.bluesteel;

import org.testcontainers.utility.DockerImageName;

/** Shared container image references for PostgreSQL + pgvector integration tests. */
public final class PostgresTestImages {

  public static final DockerImageName PGVECTOR =
      DockerImageName.parse(
              "pgvector/pgvector:0.8.7-pg16@sha256:484e838076e04939d27d3e176e91c86eea96236126023be8d3059761122e579f")
          .asCompatibleSubstituteFor("postgres");

  private PostgresTestImages() {}
}
