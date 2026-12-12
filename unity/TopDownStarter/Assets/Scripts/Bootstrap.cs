using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>
    /// Titik masuk scene. Menaruh komponen ini di satu GameObject kosong sudah cukup:
    /// kamera, arena, pemain, dan musuh dibuat dari kode.
    /// </summary>
    public class Bootstrap : MonoBehaviour
    {
        public static Bootstrap Instance { get; private set; }

        [Header("Pengaturan cepat")]
        public int enemyCount = 5;
        public float arenaHalfSize = 9f;

        public float ArenaHalfSize => arenaHalfSize;

        void Awake()
        {
            Instance = this;
            Application.targetFrameRate = 60;
            QualitySettings.vSyncCount = 0;

            var cam = BuildCamera();
            var player = BuildPlayer();
            cam.GetComponent<CameraFollow>().target = player.transform;

            BuildArena();
            for (int i = 0; i < enemyCount; i++) SpawnEnemy();
            gameObject.AddComponent<HUD>();
        }

        public void RespawnAfterDelay(float seconds)
        {
            Invoke(nameof(SpawnEnemy), seconds);
        }

        void SpawnEnemy()
        {
            if (PlayerController.Instance == null || PlayerController.Instance.IsDead) return;
            EnemyTarget.Spawn(PlayerController.Instance.transform, arenaHalfSize - 1.5f);
        }

        Camera BuildCamera()
        {
            var go = new GameObject("Main Camera");
            go.tag = "MainCamera";
            var cam = go.AddComponent<Camera>();
            cam.orthographic = true;
            cam.orthographicSize = 7f;
            cam.backgroundColor = new Color(0.09f, 0.07f, 0.06f);
            cam.clearFlags = CameraClearFlags.SolidColor;
            go.transform.position = new Vector3(0, 0, -10);
            go.AddComponent<AudioListener>();
            go.AddComponent<CameraFollow>();
            return cam;
        }

        GameObject BuildPlayer()
        {
            var go = new GameObject("Player");
            go.transform.position = Vector3.zero;
            Visuals.AddSprite(go, Visuals.Circle, new Color(0.95f, 0.89f, 0.82f), 2);
            go.transform.localScale = Vector3.one * 0.9f;

            var col = go.AddComponent<CircleCollider2D>();
            col.radius = 0.45f;

            var rb = go.AddComponent<Rigidbody2D>();
            rb.bodyType = RigidbodyType2D.Kinematic;
            rb.gravityScale = 0f;

            // laras senjata: anak objek yang ikut berputar ke arah mouse
            var gun = new GameObject("Muzzle");
            gun.transform.SetParent(go.transform, false);
            gun.transform.localPosition = new Vector3(0.55f, 0, 0);
            var gunSr = Visuals.AddSprite(gun, Visuals.Square, new Color(0.35f, 0.21f, 0.12f), 3);
            gunSr.transform.localScale = new Vector3(0.5f, 0.16f, 1f);

            var weapon = go.AddComponent<Weapon>();
            weapon.muzzle = gun.transform;

            go.AddComponent<PlayerController>();
            return go;
        }

        void BuildArena()
        {
            var floor = new GameObject("Floor");
            Visuals.AddSprite(floor, Visuals.Square, new Color(0.16f, 0.12f, 0.09f), -10);
            floor.transform.localScale = new Vector3(arenaHalfSize * 2f, arenaHalfSize * 2f, 1f);

            float t = 0.6f; // ketebalan dinding
            CreateWall("Wall Top", new Vector2(0, arenaHalfSize + t / 2), new Vector2(arenaHalfSize * 2 + t, t));
            CreateWall("Wall Bottom", new Vector2(0, -arenaHalfSize - t / 2), new Vector2(arenaHalfSize * 2 + t, t));
            CreateWall("Wall Left", new Vector2(-arenaHalfSize - t / 2, 0), new Vector2(t, arenaHalfSize * 2 + t));
            CreateWall("Wall Right", new Vector2(arenaHalfSize + t / 2, 0), new Vector2(t, arenaHalfSize * 2 + t));
        }

        void CreateWall(string name, Vector2 pos, Vector2 size)
        {
            var go = new GameObject(name);
            go.transform.position = pos;
            go.transform.localScale = new Vector3(size.x, size.y, 1);
            Visuals.AddSprite(go, Visuals.Square, new Color(0.28f, 0.20f, 0.14f), 0);
            var col = go.AddComponent<BoxCollider2D>();
            col.size = Vector2.one;
        }
    }
}
