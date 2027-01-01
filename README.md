# meta-polaris

Yocto layer for Polaris on Renesas RZ/G2L.

Polaris-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Polaris-OS](https://github.com/soccentric-polaris/Polaris-OS) and come here to change what goes into an image.

## Features

- Production, validation and 20 market-specific images
- Network setup with systemd-networkd and Wi-Fi
- A fix for the Renesas U-Boot 2024.07 recipe, whose original source commit is gone
- SWUpdate A/B updates with signed packages; the scripts set the U-Boot boot counter
- Boot log capture and disk usage checks

## Status

Known gaps:

- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Instrumentation is not in the image.** The layer has no recipe for it. Polaris-OS takes the recipe from Polaris-Instrumentation, which does not list this board as compatible.
- **Builds are not reproducible.** The Polaris-HAL, Polaris-Client and WebConfig recipes follow the latest commit of their branch, so two builds can use different sources.
- **The extra kernel settings are not used.** `recipes-kernel/linux/files/polaris-base.cfg` is present, but no recipe applies it.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap` |
| Layers needed | `core`, `meta-rz-bsp`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | `smarc-rzg2l` |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Polaris-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-polaris/Polaris-OS.git
cd Polaris-OS
make setup
make build polaris
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash polaris DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-polaris/meta-polaris.git
```

Polaris-OS checks the layer out to `meta/meta-polaris`, as set in its `kas/repos/meta-polaris.yaml`. That file follows `master`.

## Images

| Image | Use |
|---|---|
| `polaris-image` | Base system with Polaris-HAL and Polaris-Client; the other images build on it |
| `polaris-image-production` | For products: Polaris-HAL and WebConfig, without Polaris-Client |
| `polaris-image-ivv` | Production plus Polaris-Client, for verification and validation |

There are 20 more images for specific markets, such as `polaris-image-robotics` and `polaris-image-medical`. They are all in `recipes-core/images/`. They keep the validation client by default, and add compilers and debugging tools, so do not use them as they are for products.

Polaris-OS builds the production and validation images by default.

### Logging in

The `polaris` account is locked and has no password. Add an SSH key to log in.

### Disk layout

- `wic/sdimage-rzg2l.wks`: selected by Polaris-OS

| Label | Size | Purpose |
|---|---|---|
| `boot` | 512 MiB | Kernel, device tree and boot files |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `home` | 512 MiB | User data, kept by updates |

## Updates

1. `pre-install.sh` finds the inactive slot and backs up the kernel and device tree.
2. SWUpdate writes the new system to that slot.
3. `post-install.sh` points `extlinux.conf` at the new slot and allows three boot tries.
4. After the reboot, `swupdate-bootcheck` checks the kernel and device tree files and confirms the slot. `boot-watchdog` restores the old files when the tries run out.

Build an update package with `make swu polaris` in Polaris-OS. Its README explains signing keys. Never commit a private key.

## Configuration

WebConfig listens on port 8443 and, without encryption, on port 80. Change this in `recipes-apps/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/polaris-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make clean`, `make setup`, `make test` and `make lint` only print a message.

## Testing

This layer has no automated tests. Build an image in Polaris-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-kernel/` | Kernel settings and patches |
| `recipes-support/` | Support libraries and SWUpdate build settings |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-polaris fits in](docs/diagrams/system.drawio.svg)

Polaris-OS includes this layer through its kas configuration. Its recipes fetch and build Polaris-Client, Polaris-HAL and Polaris-Configuration.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
