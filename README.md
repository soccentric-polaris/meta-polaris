# meta-polaris

## Overview

meta-polaris is the Yocto layer for Polaris on the Renesas RZ/G2L. It carries image, kernel, U-Boot, SWUpdate and application recipes.

## How it fits

![How meta-polaris fits in](docs/diagrams/system.drawio.svg)

Polaris-OS includes this layer through its kas configuration. Its recipes fetch and build Polaris-Client, Polaris-HAL and Polaris-Configuration.

## Getting started

See [Getting started](docs/getting-started.md).

More detail: [docs/overview.md](docs/overview.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
