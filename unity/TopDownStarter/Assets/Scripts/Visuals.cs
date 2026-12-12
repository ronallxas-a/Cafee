using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>Pembuat sprite sederhana supaya starter ini tidak butuh aset gambar.</summary>
    public static class Visuals
    {
        static Sprite _square;
        static Sprite _circle;

        public static Sprite Square => _square != null ? _square : _square = MakeSquare(32);
        public static Sprite Circle => _circle != null ? _circle : _circle = MakeCircle(64);

        static Sprite MakeSquare(int px)
        {
            var tex = new Texture2D(px, px, TextureFormat.RGBA32, false) { filterMode = FilterMode.Bilinear };
            var cols = new Color[px * px];
            for (int i = 0; i < cols.Length; i++) cols[i] = Color.white;
            tex.SetPixels(cols);
            tex.Apply();
            return Sprite.Create(tex, new Rect(0, 0, px, px), new Vector2(0.5f, 0.5f), px);
        }

        static Sprite MakeCircle(int px)
        {
            var tex = new Texture2D(px, px, TextureFormat.RGBA32, false) { filterMode = FilterMode.Bilinear };
            var cols = new Color[px * px];
            float r = px * 0.5f;
            for (int y = 0; y < px; y++)
            for (int x = 0; x < px; x++)
            {
                float d = Vector2.Distance(new Vector2(x + 0.5f, y + 0.5f), new Vector2(r, r));
                cols[y * px + x] = d <= r ? Color.white : Color.clear;
            }
            tex.SetPixels(cols);
            tex.Apply();
            return Sprite.Create(tex, new Rect(0, 0, px, px), new Vector2(0.5f, 0.5f), px);
        }

        public static SpriteRenderer AddSprite(GameObject go, Sprite sprite, Color color, int order = 0)
        {
            var sr = go.AddComponent<SpriteRenderer>();
            sr.sprite = sprite;
            sr.color = color;
            sr.sortingOrder = order;
            return sr;
        }
    }
}
