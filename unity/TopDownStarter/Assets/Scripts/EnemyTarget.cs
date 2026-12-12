using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>Musuh dummy: mengejar pemain, kena tembakan, lalu respawn.</summary>
    public class EnemyTarget : MonoBehaviour
    {
        public float maxHp = 100f;
        public float speed = 1.8f;
        public float touchDamagePerSecond = 12f;
        public int scoreValue = 10;

        float _hp;
        Transform _target;
        SpriteRenderer _sr;
        float _hitFlash;
        float _arenaLimit = 20f;

        public static EnemyTarget Spawn(Transform target, float arenaHalfSize)
        {
            var go = new GameObject("Enemy");

            // posisi awal: acak di tepi arena, jauh dari pemain
            Vector2 dir = Random.insideUnitCircle.normalized;
            go.transform.position = dir * arenaHalfSize;

            var sr = Visuals.AddSprite(go, Visuals.Circle, new Color(0.78f, 0.36f, 0.30f), 1);
            go.transform.localScale = Vector3.one * 0.85f;

            var body = go.AddComponent<CircleCollider2D>();
            body.radius = 0.45f;

            var hitbox = go.AddComponent<Hitbox>();
            hitbox.multiplier = 1f;

            // kepala: collider kecil di atas, damage x2
            var head = new GameObject("Head");
            head.transform.SetParent(go.transform, false);
            head.transform.localPosition = new Vector3(0f, 0.42f, 0f);
            var headCol = head.AddComponent<CircleCollider2D>();
            headCol.radius = 0.2f;
            var headHitbox = head.AddComponent<Hitbox>();
            headHitbox.multiplier = 2f;

            var enemy = go.AddComponent<EnemyTarget>();
            hitbox.owner = enemy;
            headHitbox.owner = enemy;

            enemy._target = target;
            enemy._sr = sr;
            enemy._hp = enemy.maxHp;
            enemy._arenaLimit = arenaHalfSize + 1f;
            return enemy;
        }

        void Update()
        {
            if (_target == null) return;

            Vector2 toTarget = (Vector2)(_target.position - transform.position);
            float dist = toTarget.magnitude;

            if (dist > 0.9f)
            {
                Vector2 step = toTarget.normalized * speed * Time.deltaTime;
                transform.position += (Vector3)step;
            }
            else if (PlayerController.Instance != null)
            {
                PlayerController.Instance.TakeDamage(touchDamagePerSecond * Time.deltaTime);
            }

            // kedip saat kena tembakan
            if (_hitFlash > 0f)
            {
                _hitFlash -= Time.deltaTime;
                _sr.color = Color.Lerp(new Color(0.78f, 0.36f, 0.30f), Color.white, _hitFlash * 6f);
            }

            // jaga musuh tetap di dalam arena
            transform.position = new Vector3(
                Mathf.Clamp(transform.position.x, -_arenaLimit, _arenaLimit),
                Mathf.Clamp(transform.position.y, -_arenaLimit, _arenaLimit), 0f);
        }

        public void ApplyDamage(float amount)
        {
            _hp -= amount;
            _hitFlash = 0.15f;

            if (_hp <= 0f) Die();
        }

        void Die()
        {
            if (PlayerController.Instance != null) PlayerController.Instance.score += scoreValue;
            if (Bootstrap.Instance != null) Bootstrap.Instance.RespawnAfterDelay(1.5f);
            Destroy(gameObject);
        }
    }
}
