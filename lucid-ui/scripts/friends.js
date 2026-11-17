(function () {
  if (!requireAuth()) return;

  const API_URL = 'http://localhost:8080/friends';
  const searchForm = document.getElementById('friend-search-form');
  const searchInput = document.getElementById('friend-search-input');
  const searchMessage = document.getElementById('friend-search-message');
  const friendsList = document.getElementById('friends-list');

  function setSearchMessage(message) {
    searchMessage.textContent = message;
  }

  function createFriendCard(friendName, pending = false) {
    const card = document.createElement('div');
    card.className = pending ? 'friend-card pending-friend' : 'friend-card';

    const name = document.createElement('span');
    name.className = 'friend-name';
    name.textContent = pending ? `${friendName} · Pending request` : friendName;

    const actionButton = document.createElement('button');
    actionButton.type = 'button';

    if (pending) {
      actionButton.className = 'accept-friend-btn';
      actionButton.textContent = 'Accept';
      actionButton.addEventListener('click', () => acceptFriend(friendName));
    } else {
      actionButton.className = 'remove-friend-btn';
      actionButton.textContent = 'Remove';
      actionButton.addEventListener('click', () => removeFriend(friendName));
    }

    card.append(name, actionButton);
    return card;
  }

  async function loadFriends() {
    friendsList.innerHTML = '<p class="friends-status">Loading friends...</p>';

    try {
      const [friendsResponse, pendingResponse] = await Promise.all([
        authFetch(`${API_URL}/list`),
        authFetch(`${API_URL}/list/pending`),
      ]);

      if (!friendsResponse.ok || !pendingResponse.ok) {
        throw new Error('Could not load friends');
      }

      const friends = await friendsResponse.json();
      const pendingFriends = await pendingResponse.json();
      friendsList.replaceChildren();

      const pendingNames = new Set(Array.isArray(pendingFriends) ? pendingFriends : []);
      const acceptedNames = Array.isArray(friends) ? friends : [];

      if (acceptedNames.length === 0 && pendingNames.size === 0) {
        friendsList.innerHTML = '<p class="friends-status">No friends or pending requests yet.</p>';
        return;
      }

      pendingNames.forEach((friend) => friendsList.appendChild(createFriendCard(friend, true)));
      acceptedNames.forEach((friend) => friendsList.appendChild(createFriendCard(friend, false)));
    } catch (error) {
      friendsList.innerHTML = '<p class="friends-status">Could not load friends.</p>';
    }
  }

  async function addFriend(friendName) {
    setSearchMessage('Sending friend request...');

    const body = new URLSearchParams({ friendName });
    try {
      const response = await authFetch(`${API_URL}/add`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: body.toString(),
      });
      const message = await response.text();

      if (!response.ok) {
        setSearchMessage(message || 'Could not send friend request.');
        return;
      }

      setSearchMessage(message || `Friend request sent to ${friendName}.`);
      searchInput.value = '';
      await loadFriends();
    } catch (error) {
      setSearchMessage('Could not send friend request. Please try again.');
    }
  }

  async function acceptFriend(friendName) {
    const body = new URLSearchParams({ friendName });

    try {
      const response = await authFetch(`${API_URL}/accept`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: body.toString(),
      });

      if (!response.ok) {
        setSearchMessage(await response.text() || 'Could not accept friend request.');
        return;
      }

      setSearchMessage(await response.text() || `${friendName} is now your friend.`);
      await loadFriends();
    } catch (error) {
      setSearchMessage('Could not accept friend request. Please try again.');
    }
  }

  async function removeFriend(friendName) {
    if (!window.confirm(`Remove ${friendName} from your friends?`)) return;

    const body = new URLSearchParams({ friendName });
    try {
      const response = await authFetch(`${API_URL}/remove`, {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: body.toString(),
      });

      if (!response.ok) {
        throw new Error(await response.text());
      }

      await loadFriends();
    } catch (error) {
      friendsList.querySelector('.friends-status')?.remove();
    }
  }

  searchForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const friendName = searchInput.value.trim();
    if (friendName) addFriend(friendName);
  });

  loadFriends();
})();
