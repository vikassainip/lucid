(function () {
  if (!requireAuth()) {
    return;
  }

  const chatsLink = document.getElementById('chats-link');

  if (chatsLink) {
    chatsLink.setAttribute('aria-label', 'Open chats');
  }
})();
