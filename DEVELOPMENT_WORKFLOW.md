# KenCraft development workflow

## Single source of truth

- `main` is the only canonical integration branch for Minecraft Forge 1.21.1.
- `.github/workflows/build-kencraft.yml` is the only GitHub Actions workflow.
- Every push to every branch runs the canonical build.
- A feature-branch push is rejected unless an open PR to `main` already exists for that branch.
- A build on `main` is rejected unless the commit is associated with a merged PR to `main`; direct pushes do not produce a release artifact.
- PRs that remove more than 10 files fail CI unless the PR description contains the explicit `ALLOW-BULK-DELETIONS: <reason>` acknowledgement with a reason of at least 20 characters.
- Pull requests targeting `main` run the same build and packaging validation.
- Production JAR artifacts are published only from `main`; a successful feature-branch build is not proof that its code is integrated.
- Do not add parallel Forge/NeoForge workflows. CI rejects a second workflow file.

## Mandatory change process

1. Start each feature/fix branch from the latest `main`.
2. Keep all related Java, resources, textures, models, translations, Gradle and workflow changes together on that branch.
3. Open a pull request targeting `main` before continuing development on the feature branch.
4. Every subsequent push to a non-`main` branch is rejected by CI unless that branch has an open PR targeting `main`. Keep the PR open (draft is fine) while work is in progress so unfinished commits remain visible and traceable.
5. Wait for the PR build and review the complete changed-file list. Confirm that source, resources, registrations, renderers, translations, and tests are all included.
6. Merge the PR into `main` before treating the feature as part of KenCraft or starting dependent work. Never push directly to `main`; the workflow rejects commits that are not associated with a merged PR.
7. After merge, verify that the new commit is on `main` and that the main-branch build succeeds.
8. Do not use a feature-branch artifact as the server/release artifact. Only artifacts produced from `main` are release candidates.

## Preventing lost work between branches

- Never replace the complete `main` tree with the tree from a feature branch. That discards unrelated files and features even if the resulting project compiles.
- Do not consolidate branches by copying one branch's tree over another. Integrate changes through a PR diff so Git preserves unrelated work and exposes conflicts.
- If two branches contain separate features, merge each PR into the latest `main` in sequence, resolving conflicts deliberately.
- Keep long-running branches rebased/updated from `main`; do not create a new branch from an old feature branch unless the dependency is intentional and documented.
- A branch is not considered complete until its PR is merged. An open PR is the traceable record of unfinished work.

## Forge source synchronization

- `src/main/java` is the reference source tree.
- `src/forge/migrated/java` contains the Forge 1.21.1 implementation used by the build.
- Every non-overridden migrated source must remain byte-for-byte synchronized with its reference file.
- Intentional Forge-specific exceptions must be listed in `FORGE_SOURCE_OVERRIDES.md`.
- Gradle makes `verifyForgeMigrationSources` a prerequisite of `compileJava`; unsynchronized or missing migrated files fail CI.

## Artifact validation

The canonical workflow validates the Forge JAR, mod metadata, embedded Player Animator integration, registered entity renderers, animation clips, model JSON, and PNG resources. It rejects ambiguous production JARs and uploads exactly one artifact named `Kencraft-Ver<run number>` from `main`.

A successful CI build proves compilation and packaging only. Gameplay persistence, multiplayer behavior, NPC behavior, mission progression, and visual correctness still require in-game tests.


## Automated integration safeguards

The canonical workflow enforces the following:
- Feature-branch builds require an open pull request targeting `main`.
- Builds on `main` require the pushed commit to be associated with a merged pull request.
- A pull request that removes more than 10 files requires an explicit `ALLOW-BULK-DELETIONS: <reason>` explanation in its description.
- The single-workflow check rejects parallel or renamed CI workflows.
- Forge migration source synchronization and JAR validation remain mandatory.

The bulk-deletion acknowledgement is not a convenience switch. Use it only after reviewing each deleted file and explaining why its removal is intentional and how its functionality is handled.

## Required GitHub repository setting

For protection **before** a direct push reaches `main`, the repository owner must enable branch protection or a repository ruleset for `main`: require pull requests before merging, require the canonical `Build KenCraft (Forge 1.21.1) / build-kencraft` status check, require the branch to be up to date, and block force pushes and branch deletion. The connected GitHub integration can edit repository code but does not have permission to read or change the branch-protection settings. The workflow checks still fail direct-main builds and stop their artifact publication, but branch protection is the final pre-merge barrier.
