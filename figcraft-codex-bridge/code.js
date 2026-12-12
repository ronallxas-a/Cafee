// Bridge read-only untuk membagikan struktur desain kepada Codex.
// API ini mengikuti format plugin Figma-compatible yang dipakai FigCraft.
figma.showUI(__html__, { width: 390, height: 520, title: "Codex Design Bridge" });

function nodeSummary(node, depth) {
  const result = {
    id: node.id,
    name: node.name,
    type: node.type,
    visible: node.visible,
    x: Math.round(node.x || 0),
    y: Math.round(node.y || 0),
    width: Math.round(node.width || 0),
    height: Math.round(node.height || 0)
  };

  if (depth > 0 && "children" in node) {
    result.children = node.children.map((child) => nodeSummary(child, depth - 1));
  }
  return result;
}

function sendPayload(kind, payload) {
  figma.ui.postMessage({ type: "payload", kind, payload: JSON.stringify(payload, null, 2) });
}

figma.ui.onmessage = (message) => {
  if (message.type === "selection") {
    const selection = figma.currentPage.selection;
    sendPayload("Pilihan aktif", {
      document: figma.root.name,
      page: figma.currentPage.name,
      selection: selection.map((node) => nodeSummary(node, 3))
    });
  }

  if (message.type === "page") {
    sendPayload("Halaman aktif", {
      document: figma.root.name,
      page: figma.currentPage.name,
      layers: figma.currentPage.children.map((node) => nodeSummary(node, 2))
    });
  }

  if (message.type === "close") figma.closePlugin();
};
