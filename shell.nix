{
  pkgs ? import <nixpkgs> { },
}:
pkgs.mkShell {
  packages = [ pkgs.jdk25 ];
  JAVA_HOME = "${pkgs.jdk25}";
  LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath (
    with pkgs;
    [
      libGL
      wayland
      libxkbcommon
      openal
      libX11
      libXcursor
      libXrandr
      libXi
      libXxf86vm
      libXext
      libXrender
    ]
  );
}
