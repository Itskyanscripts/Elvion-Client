import { world } from "@minecraft/server";
import { ActionFormData, ModalFormData } from "@minecraft/server-ui";

const WAYPOINTS_KEY = "elvion:waypoints";
const MAX_WAYPOINTS = 30;

function getWaypoints(player) {
  try {
    const raw = player.getDynamicProperty(WAYPOINTS_KEY);
    const parsed = typeof raw === "string" ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function saveWaypoints(player, saved) {
  player.setDynamicProperty(WAYPOINTS_KEY, JSON.stringify(saved.slice(-MAX_WAYPOINTS)));
}

function positionText(player) {
  const p = player.location;
  return `X: ${Math.floor(p.x)}  Y: ${Math.floor(p.y)}  Z: ${Math.floor(p.z)}\nDimension: ${player.dimension.id}`;
}

async function showForm(player, form) {
  try {
    return await form.show(player);
  } catch {
    player.sendMessage("§cElvion couldn't open that screen. Try again.");
    return undefined;
  }
}

async function openLauncher(player) {
  const form = new ActionFormData()
    .title("§5ELVION CLIENT")
    .body("§7Select a tool to launch.")
    .button("§dWaypoint Book\n§8Save and review locations")
    .button("§dCoordinate Finder\n§8View your current position")
    .button("§dQuick Status\n§8Player and world information");

  const response = await showForm(player, form);
  if (!response || response.canceled) return;

  if (response.selection === 0) return openWaypointBook(player);
  if (response.selection === 1) return openCoordinates(player);
  if (response.selection === 2) return openQuickStatus(player);
}

async function openCoordinates(player) {
  const response = await showForm(player, new ActionFormData()
    .title("§5COORDINATE FINDER")
    .body(positionText(player))
    .button("Refresh coordinates")
    .button("Back to Elvion"));

  if (!response || response.canceled) return;
  if (response.selection === 0) return openCoordinates(player);
  return openLauncher(player);
}

async function openQuickStatus(player) {
  const response = await showForm(player, new ActionFormData()
    .title("§5QUICK STATUS")
    .body(`Player: ${player.name}\n${positionText(player)}\n\n§dElvion Client v1.0.0\n§7Supported Bedrock Script API`)
    .button("Back to Elvion"));

  if (response && !response.canceled) return openLauncher(player);
}

async function openWaypointBook(player) {
  const saved = getWaypoints(player);
  const list = saved.length
    ? saved.map((w, i) => `${i + 1}. ${w.name} — ${w.coords} (${w.dimension})`).join("\n")
    : "No waypoints saved yet.";

  const response = await showForm(player, new ActionFormData()
    .title("§5WAYPOINT BOOK")
    .body(list)
    .button("Save current location")
    .button("Back to Elvion"));

  if (!response || response.canceled) return;
  if (response.selection === 1) return openLauncher(player);
  if (response.selection !== 0) return;

  if (saved.length >= MAX_WAYPOINTS) {
    player.sendMessage(`§cElvion: waypoint limit is ${MAX_WAYPOINTS}. Remove old entries before saving more.`);
    return openWaypointBook(player);
  }

  const nameResponse = await showForm(player, new ModalFormData()
    .title("§5SAVE WAYPOINT")
    .textField("Waypoint name", "e.g. Home", "My Waypoint"));

  if (!nameResponse || nameResponse.canceled) return openWaypointBook(player);

  const name = String(nameResponse.formValues?.[0] ?? "My Waypoint").trim().slice(0, 32) || "My Waypoint";
  const p = player.location;
  saved.push({
    name,
    coords: `${Math.floor(p.x)}, ${Math.floor(p.y)}, ${Math.floor(p.z)}`,
    dimension: player.dimension.id
  });
  saveWaypoints(player, saved);
  player.sendMessage(`§aElvion: waypoint "${name}" saved.`);
  return openWaypointBook(player);
}

world.afterEvents.itemUse.subscribe((event) => {
  if (event.itemStack.typeId !== "minecraft:compass") return;
  void openLauncher(event.source);
});

world.afterEvents.playerSpawn.subscribe((event) => {
  if (!event.initialSpawn) return;
  event.player.sendMessage("§5Elvion Client §7loaded. Use a §fCompass §7to open the launcher.");
});
