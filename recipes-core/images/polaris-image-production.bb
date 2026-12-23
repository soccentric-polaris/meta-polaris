SUMMARY = "Polaris OS production image"
DESCRIPTION = "Polaris platform base with HAL, WebConfig and Instrumentation (where the board supports it). No validation client."
LICENSE = "AGPL-3.0-only"

POLARIS_VALIDATION_PACKAGES = ""

require recipes-core/images/polaris-image.bb

IMAGE_INSTALL:append = " \
    polaris-hal \
    webconfigd webconfig-static webconfig-schemas webconfig-manifest \
"
