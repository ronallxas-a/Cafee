using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>HUD memakai OnGUI supaya tidak perlu setup Canvas/TextMeshPro.</summary>
    public class HUD : MonoBehaviour
    {
        GUIStyle _label;
        GUIStyle _big;
        Texture2D _bar;

        void EnsureStyles()
        {
            if (_bar == null) _bar = Texture2D.whiteTexture;
            if (_label != null) return;

            _label = new GUIStyle(GUI.skin.label) { fontSize = 16, fontStyle = FontStyle.Bold };
            _label.normal.textColor = new Color(0.98f, 0.95f, 0.90f);

            _big = new GUIStyle(_label) { fontSize = 34, alignment = TextAnchor.MiddleCenter };
        }

        void OnGUI()
        {
            EnsureStyles();
            var p = PlayerController.Instance;
            if (p == null) return;

            // HP bar
            float w = 220f;
            GUI.color = new Color(0f, 0f, 0f, 0.5f);
            GUI.DrawTexture(new Rect(20, 20, w, 22), _bar);
            GUI.color = new Color(0.78f, 0.24f, 0.22f);
            GUI.DrawTexture(new Rect(22, 22, (w - 4) * Mathf.Clamp01(p.hp / p.maxHp), 18), _bar);
            GUI.color = Color.white;

            GUI.Label(new Rect(20, 46, 300, 24), $"HP {Mathf.CeilToInt(p.hp)} / {Mathf.RoundToInt(p.maxHp)}", _label);
            GUI.Label(new Rect(20, 72, 300, 24), $"Skor {p.score}", _label);

            // amunisi
            var gun = p.weapon;
            string ammoText = gun == null ? "-" : (gun.IsReloading ? "RELOAD..." : $"{gun.ammo} / {gun.magSize}   [R] reload");
            GUI.Label(new Rect(Screen.width - 340, 20, 320, 24), ammoText, _label);

            // petunjuk
            GUI.Label(new Rect(20, Screen.height - 34, 600, 24),
                "WASD gerak · mouse bidik · klik kiri tembak · R reload", _label);

            // game over
            if (p.IsDead)
            {
                GUI.color = new Color(0f, 0f, 0f, 0.65f);
                GUI.DrawTexture(new Rect(0, 0, Screen.width, Screen.height), _bar);
                GUI.color = Color.white;

                GUI.Label(new Rect(0, Screen.height / 2f - 60, Screen.width, 60), "GAME OVER", _big);
                GUI.Label(new Rect(0, Screen.height / 2f + 10, Screen.width, 40),
                    $"Skor akhir: {p.score}  —  tekan Enter untuk ulang", _big);
            }
        }
    }
}
