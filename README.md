# Silver Care · Project 03

| Version | Source | Screenshots |
|---|---|---|
| Original | [Two-person school project](original/source/README.md) at `c1e9b0c` | [Desktop checkout](original/review/evidence/checkout-1440.png) · [Mobile checkout](original/review/evidence/checkout-390.png) |
| Revamp | [Portfolio source](revamp/source/README.md) from the local `booking-revamp` branch at `4ab23ad` | [Desktop checkout](revamp/review/evidence/checkout-1440.png) · [Mobile confirmation](revamp/review/evidence/confirmation-390.png) · [Validation](revamp/review/evidence/checkout-error-390.png) |

The exact graded revision is unverified. The later changes were verified locally with Java 21, Tomcat, MySQL and Edge. A fictional S$100 visit became S$109 after GST. The [original](original/review/fixture.sql) and [revamp](revamp/review/fixture.sql) fixtures cover the tested flow. The 25 revamp checks covered price consistency, schedule validation, repeat confirmation and recovery from a failed save.

This private repository contains the reviewed source and synthetic screenshots. Full Git history, bundled dependencies, course artwork, and workspace-specific rehearsal scripts are preserved locally. The original group repository is separate.
