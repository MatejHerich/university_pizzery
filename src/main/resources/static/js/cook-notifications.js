document.addEventListener('DOMContentLoaded', () => {
    const board = document.getElementById('cook-board');
    if (!board) {
        return;
    }

    const pollUrl = board.dataset.pollUrl;
    const initialCount = Number(board.dataset.initialCount || 0);
    const initialLatestId = Number(board.dataset.initialLatestId || 0);
    const baseTitle = document.title;

    const alertBox = document.getElementById('new-orders-alert');
    const alertText = document.getElementById('new-orders-alert-text');
    const badge = document.getElementById('new-orders-badge');
    const lastCheckEl = document.getElementById('last-check-time');
    const reloadBtn = document.getElementById('reload-orders-btn');

    if (reloadBtn) {
        reloadBtn.addEventListener('click', () => window.location.reload());
    }

    const formatTime = (date) => date.toLocaleTimeString('sk-SK', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });

    const updateLastCheck = () => {
        if (lastCheckEl) {
            lastCheckEl.textContent = formatTime(new Date());
        }
    };

    const checkNewOrders = async () => {
        try {
            const response = await fetch(pollUrl, {
                headers: { 'Accept': 'application/json' },
                credentials: 'same-origin'
            });

            if (!response.ok) {
                return;
            }

            const contentType = response.headers.get('content-type') || '';
            if (!contentType.includes('application/json')) {
                return;
            }

            const data = await response.json();
            const currentCount = Number(data.newOrdersCount || 0);
            const currentLatestId = Number(data.latestOrderId || 0);

            updateLastCheck();

            if (badge) {
                badge.textContent = String(currentCount);
            }

            const hasNewArrivals = currentCount > initialCount
                || (currentLatestId > 0 && currentLatestId > initialLatestId);

            if (hasNewArrivals) {
                if (alertText) {
                    alertText.textContent = ` Aktuálne čaká ${currentCount} nových objednávok na prevzatie.`;
                }
                if (alertBox) {
                    alertBox.classList.remove('d-none');
                }
                document.title = `(${currentCount}) ${baseTitle}`;
            } else if (currentCount !== initialCount) {
                document.title = baseTitle;
            }
        } catch (err) {
            console.warn('Nepodarilo sa skontrolovať nové objednávky:', err);
        }
    };

    updateLastCheck();
    setInterval(checkNewOrders, 10000);
});