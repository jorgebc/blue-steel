# Backend image releasing

The API image is published as `ghcr.io/jorgebc/blue-steel/api`.

## Tags

- `latest`: the latest backend image published from `main`; Render DEV uses this tag.
- `sha-<7>`: the short commit SHA, for example `sha-55a58d6`; use this for immutable deployments.
- `X.Y.Z`: the semantic version from a `vX.Y.Z` Git tag.

Every push that publishes an image also receives a `sha-<7>` tag. Git tags also receive the matching `X.Y.Z` tag.

## Cut a release

Create and push an annotated repository tag when the release is ready on `main`:

```bash
git tag -a vX.Y.Z -m "Release vX.Y.Z"
git push origin vX.Y.Z
```

The repository convention is to tag only merged `main` commits. Do not run this workflow against an arbitrary branch or use a moving tag as a production pin.

## Production digest pinning

Render DEV may continue pulling `latest`, but PROD must pin an immutable image tag or digest. The short SHA tag is convenient for explicit rollbacks; the registry digest is the strongest immutability guarantee.

Read a published digest:

```bash
docker buildx imagetools inspect ghcr.io/jorgebc/blue-steel/api:<tag>
```

Use the `Digest: sha256:...` value in the PROD Compose file. Pinning `latest`, `X.Y.Z`, or `sha-<7>` without a digest is not an immutable deployment.

## Environment JVM sizing

The image default is environment-neutral:

```text
-XX:+UseSerialGC -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=50 -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=64m -XX:MaxDirectMemorySize=32m -Xss512k -XX:+ExitOnOutOfMemoryError
```

Each environment owns the final heap sizing. If an environment replaces `JAVA_TOOL_OPTIONS`, it replaces the whole string and must include every required flag.

Render DEV previously used fixed heap values. Set this explicitly in the Render environment only:

```text
-XX:+UseSerialGC -Xms128m -Xmx256m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=64m -XX:MaxDirectMemorySize=32m -Xss512k -XX:+ExitOnOutOfMemoryError
```

PROD on the QNAP NAS sets its own limits and JVM options explicitly in the NAS Compose/environment configuration. Do not bake a 512 MB Render assumption into the image.

## GHCR package visibility

After the first push, open the GitHub package at `https://github.com/orgs/jorgebc/packages/container/blue-steel%2Fapi` and set:

1. The package to public.
2. **Manage Actions access** or **Package settings** to connect the package to `jorgebc/blue-steel`.
3. Ensure package administration is limited to maintainers and publishing remains restricted to GitHub Actions.
