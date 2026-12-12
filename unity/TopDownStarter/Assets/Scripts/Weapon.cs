using System.Collections;
using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>
    /// Senjata hitscan: fire rate, spread, ammo, reload, tracer.
    /// Semua nilai bisa diubah dari Inspector saat Play.
    /// </summary>
    public class Weapon : MonoBehaviour
    {
        [Header("Tembakan")]
        public Transform muzzle;
        public float damage = 25f;
        public float range = 25f;
        public float fireRate = 8f;      // tembakan per detik
        public float spreadDeg = 2.5f;   // sudut acak (membesar = kurang akurat)

        [Header("Amunisi")]
        public int magSize = 12;
        public int ammo;
        public float reloadTime = 1.2f;

        float _nextFireTime;
        float _reloadEndsAt;
        Vector2 _aim = Vector2.right;

        public bool IsReloading => Time.time < _reloadEndsAt;

        void Awake()
        {
            if (muzzle == null) muzzle = transform;
            ammo = magSize;
        }

        /// <summary>Dipanggil tiap frame oleh PlayerController.</summary>
        public void SetAim(Vector2 direction)
        {
            if (direction.sqrMagnitude < 0.0001f) return;
            _aim = direction.normalized;
            float angle = Mathf.Atan2(_aim.y, _aim.x) * Mathf.Rad2Deg;
            transform.rotation = Quaternion.Euler(0f, 0f, angle);
        }

        public void TryFire()
        {
            if (IsReloading) return;
            if (Time.time < _nextFireTime) return;

            if (ammo <= 0)
            {
                Reload();
                return;
            }

            _nextFireTime = Time.time + 1f / Mathf.Max(0.01f, fireRate);
            ammo--;
            Fire();
        }

        public void Reload()
        {
            if (IsReloading || ammo >= magSize) return;
            _reloadEndsAt = Time.time + reloadTime;
        }

        void Update()
        {
            // isi peluru tepat saat reload selesai
            if (ammo < magSize && !IsReloading && _reloadEndsAt > 0f)
            {
                ammo = magSize;
                _reloadEndsAt = 0f;
            }
        }

        void Fire()
        {
            Vector2 origin = muzzle != null ? (Vector2)muzzle.position : (Vector2)transform.position;

            // spread: putar arah tembak secara acak
            float jitter = Random.Range(-spreadDeg, spreadDeg) * Mathf.Deg2Rad;
            float baseAngle = Mathf.Atan2(_aim.y, _aim.x);
            Vector2 dir = new Vector2(Mathf.Cos(baseAngle + jitter), Mathf.Sin(baseAngle + jitter));

            Vector2 end = origin + dir * range;

            // hitscan: cari objek pertama yang punya Hitbox
            var hits = Physics2D.RaycastAll(origin, dir, range);
            RaycastHit2D? nearest = null;

            foreach (var h in hits)
            {
                if (h.collider == null) continue;
                if (h.collider.transform.IsChildOf(transform)) continue; // jangan kena diri sendiri
                if (nearest == null || h.distance < nearest.Value.distance) nearest = h;
            }

            if (nearest != null)
            {
                end = nearest.Value.point;
                var hb = nearest.Value.collider.GetComponentInParent<Hitbox>();
                if (hb != null) hb.TakeDamage(damage);
            }

            StartCoroutine(ShowTracer(origin, end));
        }

        IEnumerator ShowTracer(Vector2 a, Vector2 b)
        {
            var go = new GameObject("Tracer");
            var lr = go.AddComponent<LineRenderer>();
            lr.positionCount = 2;
            lr.SetPosition(0, new Vector3(a.x, a.y, 0f));
            lr.SetPosition(1, new Vector3(b.x, b.y, 0f));
            lr.startWidth = 0.05f;
            lr.endWidth = 0.02f;
            lr.material = new Material(Shader.Find("Sprites/Default"));
            lr.startColor = new Color(1f, 0.85f, 0.55f, 0.9f);
            lr.endColor = new Color(1f, 0.75f, 0.4f, 0.1f);
            lr.sortingOrder = 5;

            yield return new WaitForSeconds(0.05f);
            Destroy(go);
        }
    }
}
