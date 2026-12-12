using UnityEngine;
using UnityEngine.SceneManagement;

namespace KopiAI.Starter
{
    /// <summary>Gerak WASD, bidik ke mouse, tembak klik kiri.</summary>
    public class PlayerController : MonoBehaviour
    {
        public static PlayerController Instance { get; private set; }

        [Header("Statistik")]
        public float moveSpeed = 5.5f;
        public float maxHp = 100f;
        public float hp;
        public int score;

        public Weapon weapon;

        public bool IsDead => hp <= 0f;

        void Awake()
        {
            Instance = this;
            hp = maxHp;
            weapon ??= GetComponent<Weapon>();
        }

        void Update()
        {
            if (IsDead)
            {
                if (Input.GetKeyDown(KeyCode.Return)) Restart();
                return;
            }

            // 1) gerak: input dinormalisasi supaya diagonal tidak lebih cepat
            Vector2 input = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
            if (input.sqrMagnitude > 1f) input.Normalize();
            transform.position += (Vector3)(input * moveSpeed * Time.deltaTime);

            // 2) jaga pemain tetap di dalam arena
            float limit = Bootstrap.Instance != null ? Bootstrap.Instance.ArenaHalfSize - 0.6f : 20f;
            transform.position = new Vector3(
                Mathf.Clamp(transform.position.x, -limit, limit),
                Mathf.Clamp(transform.position.y, -limit, limit), 0f);

            // 3) bidik: ubah posisi mouse layar -> dunia
            Vector3 mouseWorld = Camera.main.ScreenToWorldPoint(Input.mousePosition);
            Vector2 aim = (Vector2)(mouseWorld - transform.position);
            weapon.SetAim(aim);

            if (Input.GetMouseButton(0)) weapon.TryFire();
            if (Input.GetKeyDown(KeyCode.R)) weapon.Reload();
        }

        public void TakeDamage(float amount)
        {
            if (IsDead) return;
            hp = Mathf.Max(0f, hp - amount);
        }

        void Restart()
        {
            var scene = SceneManager.GetActiveScene();
            if (scene.buildIndex >= 0) SceneManager.LoadScene(scene.buildIndex);
            else Debug.LogWarning("[KopiAI] Simpan scene ke Build Settings supaya Enter bisa mengulang.");
        }
    }
}
