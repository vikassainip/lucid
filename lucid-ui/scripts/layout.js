(function () {
  if (!requireAuth()) return;

  const page = document.body.dataset.page;

  const header = document.createElement('header');
  header.className = 'app-header';
  header.innerHTML = `
    <a class="app-logo" href="home.html" aria-label="Lucid home">Lucid</a>
    <button class="profile-btn" type="button" aria-label="Open profile">Profile</button>
  `;

  const sidebar = document.createElement('aside');
  sidebar.className = 'app-sidebar';
  sidebar.innerHTML = `
    <nav aria-label="Primary navigation">
      <a href="home.html" ${page === 'home' ? 'class="active"' : ''}>Home</a>
      <a href="friends.html" ${page === 'friends' ? 'class="active"' : ''}>Friends</a>
      <a href="chats.html" ${page === 'chats' ? 'class="active"' : ''}>Chats</a>
    </nav>
  `;

  document.body.prepend(sidebar);
  document.body.prepend(header);
})();
