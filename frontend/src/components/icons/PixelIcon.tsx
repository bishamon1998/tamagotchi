import "./PixelIcon.css";

/** Shared frame for the pixel-art icons: hidden from screen readers (the buttons carry the text), sharp when scaled. */
export function PixelIcon({ src }: { src: string }) {
  return <img className="pixel-icon" src={src} alt="" aria-hidden="true" />;
}
