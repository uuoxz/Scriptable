// Matrix Rain — стандартный Android AppWidget, без обоев и оверлея.
const widget = new ListWidget();
widget.backgroundColor = Color.black();
widget.setPadding(8, 8, 8, 8);
// Статичный резервный вид и предпросмотр внутри Scriptable.
for (const line of ["ア 0 ク 1 ヤ 7", "1 キ 0 エ 3 カ", "ロ 4 サ 0 ツ 1", "0 メ 9 ナ 1 ワ", "シ 3 0 ユ 8 コ"]) {
  const text = widget.addText(line);
  text.font = Font.regularMonospacedSystemFont(12);
  text.textColor = new Color("#00FF41");
  text.centerAlignText();
}
widget.setAnimation("matrix", {
  fps: "max",
  quality: "4k",
  format: "rgb565",
  frames: 48,
  speed: 1,
  density: 100,
  color: "#00FF41",
  background: "#000000"
});
Script.setWidget(widget);
Script.complete();
