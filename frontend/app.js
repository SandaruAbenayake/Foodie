const API_BASE_URL = "http://localhost:8080/api/v1";

const form = document.querySelector("#user-form");
const idInput = document.querySelector("#user-id");
const nameInput = document.querySelector("#user-name");
const submitButton = document.querySelector("#submit-button");
const cancelButton = document.querySelector("#cancel-button");
const refreshButton = document.querySelector("#refresh-button");
const userList = document.querySelector("#user-list");
const userCount = document.querySelector("#user-count");
const status = document.querySelector("#status");

let editingUserId = null;

function setStatus(message, type = "") {
  status.textContent = message;
  status.className = `status ${type}`;
}

function resetForm() {
  form.reset();
  editingUserId = null;
  idInput.readOnly = false;
  submitButton.textContent = "Add user";
  cancelButton.hidden = true;
}

function renderUsers(users) {
  userCount.textContent = `${users.length} ${users.length === 1 ? "user" : "users"}`;
  userList.replaceChildren();

  if (users.length === 0) {
    const row = document.createElement("tr");
    row.innerHTML = '<td class="empty-state" colspan="3">No users yet. Add the first one above.</td>';
    userList.append(row);
    return;
  }

  users.forEach((user) => {
    const row = document.createElement("tr");
    const idCell = document.createElement("td");
    const nameCell = document.createElement("td");
    const actionsCell = document.createElement("td");
    const editButton = document.createElement("button");
    const deleteButton = document.createElement("button");

    idCell.textContent = user.id;
    nameCell.textContent = user.name;
    editButton.textContent = "Edit";
    editButton.className = "table-button";
    editButton.addEventListener("click", () => startEditing(user));
    deleteButton.textContent = "Delete";
    deleteButton.className = "table-button danger-button";
    deleteButton.addEventListener("click", () => deleteUser(user));

    actionsCell.className = "actions";
    actionsCell.append(editButton, deleteButton);
    row.append(idCell, nameCell, actionsCell);
    userList.append(row);
  });
}

async function fetchUsers(clearStatus = true) {
  if (clearStatus) setStatus("");
  userCount.textContent = "Loading users...";
  try {
    const response = await fetch(`${API_BASE_URL}/getusers`);
    if (!response.ok) throw new Error("Unable to load users.");
    renderUsers(await response.json());
  } catch (error) {
    userCount.textContent = "Users unavailable";
    userList.replaceChildren();
    setStatus("Could not reach the API. Start the Spring Boot application on port 8080.", "error");
  }
}

function startEditing(user) {
  editingUserId = user.id;
  idInput.value = user.id;
  nameInput.value = user.name;
  idInput.readOnly = true;
  submitButton.textContent = "Save changes";
  cancelButton.hidden = false;
  nameInput.focus();
  setStatus(`Editing user ${user.id}.`);
}

async function deleteUser(user) {
  if (!window.confirm(`Delete ${user.name}?`)) return;
  try {
    const response = await fetch(`${API_BASE_URL}/deleteuser`, {
      method: "DELETE",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ id: user.id, name: user.name })
    });
    if (!response.ok) throw new Error("Unable to delete user.");
    if (editingUserId === user.id) resetForm();
    setStatus("User deleted.", "success");
    await fetchUsers(false);
  } catch (error) {
    setStatus("Could not delete that user.", "error");
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const user = { id: Number(idInput.value), name: nameInput.value.trim() };
  const endpoint = editingUserId === null ? "adduser" : "updateuser";
  const successMessage = editingUserId === null ? "User added." : "User updated.";

  try {
    submitButton.disabled = true;
    const response = await fetch(`${API_BASE_URL}/${endpoint}`, {
      method: editingUserId === null ? "POST" : "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(user)
    });
    if (!response.ok) throw new Error("Unable to save user.");
    resetForm();
    setStatus(successMessage, "success");
    await fetchUsers(false);
  } catch (error) {
    setStatus("Could not save that user. Check the ID and API connection.", "error");
  } finally {
    submitButton.disabled = false;
  }
});

cancelButton.addEventListener("click", () => {
  resetForm();
  setStatus("");
});
refreshButton.addEventListener("click", fetchUsers);

fetchUsers();
