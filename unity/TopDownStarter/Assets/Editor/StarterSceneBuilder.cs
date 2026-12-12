#if UNITY_EDITOR
using System.IO;
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;

namespace KopiAI.Starter.EditorTools
{
    /// <summary>Menu: Tools → KopiAI → Buat Scene Starter.</summary>
    public static class StarterSceneBuilder
    {
        [MenuItem("Tools/KopiAI/Buat Scene Starter")]
        public static void BuildScene()
        {
            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

            var go = new GameObject("Bootstrap");
            go.AddComponent<Bootstrap>();

            Directory.CreateDirectory("Assets/Scenes");
            const string path = "Assets/Scenes/Main.unity";
            EditorSceneManager.SaveScene(scene, path);

            EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(path, true) };
            AssetDatabase.Refresh();

            Debug.Log("[KopiAI] Scene starter dibuat di " + path + " — tekan Play.");
        }
    }
}
#endif
