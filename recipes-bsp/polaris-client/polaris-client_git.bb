SUMMARY = "Polaris Client — gRPC daemon for IV&V hardware validation"
DESCRIPTION = "Daemon that streams HAL results to the Polaris server and exposes \
the HAL service. Built against the Polaris-HAL sources (sibling checkout \
at ../Polaris-HAL, as the upstream CMake expects)."
HOMEPAGE = "https://github.com/soccentric-polaris/Polaris-Client"
LICENSE = "AGPL-3.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

SRC_URI = " \
    git://github.com/soccentric-polaris/Polaris-Client.git;protocol=https;branch=master;name=client;destsuffix=Polaris-Client \
    git://github.com/soccentric-polaris/Polaris-HAL.git;protocol=https;branch=master;name=hal;destsuffix=Polaris-HAL \
"
SRCREV_client = "${AUTOREV}"
# Client and HAL both follow master; the Client's protos must match the HAL's.
SRCREV_hal = "${AUTOREV}"
SRCREV_FORMAT = "client_hal"

PV = "0.1.0+git${SRCPV}"
S = "${WORKDIR}/Polaris-Client"

inherit cmake systemd pkgconfig

DEPENDS = "protobuf protobuf-native grpc grpc-native abseil-cpp spdlog tomlplusplus yaml-cpp sqlite3"

OECMAKE_SOURCEPATH = "${S}"
OECMAKE_EXTRA_OECMAKE = " \
    -DGRPC_CPP_PLUGIN=${STAGING_BINDIR_NATIVE}/grpc_cpp_plugin \
    -DPROTOC_EXECUTABLE=${STAGING_BINDIR_NATIVE}/protoc \
"

do_configure:prepend() {
    # Same workaround as polaris-hal: use pkg-config for gRPC (the gRPC CMake
    # config re-includes protobuf and conflicts with the one already found).
    sed -i -e 's/find_package(gRPC CONFIG QUIET)/set(gRPC_FOUND FALSE)/' ${S}/CMakeLists.txt
    sed -i -e 's/find_package(gRPC CONFIG QUIET)/set(gRPC_FOUND FALSE)/' \
           -e 's/if(gRPC_FOUND)/if(FALSE)/' ${WORKDIR}/Polaris-HAL/protos/CMakeLists.txt
}

CXXFLAGS:append = " -Wno-error=unused-result"
LDFLAGS:append = " -Wl,--copy-dt-needed-entries"

# The upstream unit runs as User=polaris with StateDirectory=polaris
SYSTEMD_SERVICE:${PN} = "polaris-client.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} += " \
    ${sysconfdir}/polaris \
    ${nonarch_libdir}/systemd/system/polaris-client.service \
"
RDEPENDS:${PN} = "polaris-hal"
