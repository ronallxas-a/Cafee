using UnityEngine;

namespace KopiAI.Starter
{
    /// <summary>
    /// Area yang bisa kena tembakan. Multiplier 1 = badan, 2 = kepala.
    /// Dipisah dari musuh supaya konsep hitbox terlihat jelas.
    /// </summary>
    public class Hitbox : MonoBehaviour
    {
        public float multiplier = 1f;
        public EnemyTarget owner;

        public void TakeDamage(float amount)
        {
            if (owner == null) return;
            owner.ApplyDamage(amount * multiplier);
        }
    }
}
