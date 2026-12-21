# Publishing GraphView

## 1. Set up once

1. Sign in at [central.sonatype.com](https://central.sonatype.com) and add the namespace `io.github.nsaveek`.
   To verify it, create a public GitHub repository named after the key they show you. You can delete it afterwards.
2. Create a signing key and upload the public half:
   ```bash
   gpg --full-generate-key
   gpg --list-keys
   gpg --keyserver keyserver.ubuntu.com --send-keys YOUR_KEY_ID
   gpg --armor --export-secret-keys YOUR_KEY_ID > key.gpg
   ```
   Keep `key.gpg` private and back it up.
3. Generate a user token at [central.sonatype.com/usertoken](https://central.sonatype.com/usertoken).
4. In GitHub, under **Settings > Secrets and variables > Actions**, add:

   | Secret | Value |
   |---|---|
   | `MAVEN_CENTRAL_USERNAME` | Token username |
   | `MAVEN_CENTRAL_PASSWORD` | Token password |
   | `SIGNING_KEY_ID` | Last 8 characters of the key ID |
   | `SIGNING_PASSWORD` | Key passphrase |
   | `GPG_KEY_CONTENTS` | Full contents of `key.gpg` |

## 2. Release

1. Finish "Before release" in [tasks.md](tasks.md).
2. Check `version` in `gradle.properties` and date the changelog entry.
3. Publish a GitHub release whose tag is exactly the version, such as `1.0.0`. The workflow tests and uploads.
4. Open [Deployments](https://central.sonatype.com/publishing/deployments), check the upload and click **Publish**.
   **This is permanent:** a version on Maven Central cannot be changed or deleted.
5. Try the dependency in a new project before announcing it.

## 3. List it

Do this after the release is on Maven Central.

| Where | How |
|---|---|
| [klibs.io](https://klibs.io/faq) (JetBrains' KMP catalog) | Automatic. Check `klibs.io/package/io.github.nsaveek/graphview/1.0.0/status` |
| [composelibraries.com](https://www.composelibraries.com) | [Submission form](https://tally.so/r/3y0voX) |
| [Awesome Compose Multiplatform](https://github.com/compose-multiplatform/awesome) | Pull request |
| [Android Arsenal](https://android-arsenal.com/details/1/8138) | GraphView is already listed, but marked **Retired** since August 2020. Ask through their contact form to update it |
| [Awesome Kotlin Multiplatform](https://github.com/terrakok/kmp-awesome) | **Later.** Their rules ask for about 50 stars and a link to a project that uses the library, other than your own sample. Then open a pull request adding the entry below to "Compose UI" |
| GitHub topics | `kotlin-multiplatform`, `compose-multiplatform`, `compose`, `chart`, `graph`, `android`, `ios` |

### Entry for Awesome Kotlin Multiplatform

```markdown
[GraphView](https://github.com/NsAveek/GraphView) - Simple gradient line graph for Compose Multiplatform
[![GitHub Repo stars](https://img.shields.io/github/stars/NsAveek/GraphView?style=flat)](https://github.com/NsAveek/GraphView)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.nsaveek/graphview)](https://central.sonatype.com/artifact/io.github.nsaveek/graphview)
> An animated gradient line graph with tap-to-read values that looks finished without styling. Android, iOS and desktop.
```

### Message for Android Arsenal

> Hi, I maintain Aesthetic GraphView (https://android-arsenal.com/details/1/8138), which is marked as retired.
> I have released version 1.0.0, a full rewrite for Compose Multiplatform that supports Android, iOS and desktop.
> Could you please reactivate the listing and update it?
> Repository: https://github.com/NsAveek/GraphView
> Maven Central: io.github.nsaveek:graphview:1.0.0

### Short description

> GraphView is a simple, animated gradient line graph for Compose Multiplatform. It looks good with no styling, lets
> users tap to read values, and runs on Android, iOS and desktop.
