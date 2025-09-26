function redeemReward(rewardId) {
    if(confirm('Are you sure you want to redeem this reward?')) {
        const csrfToken = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

        const headers = new Headers();
        headers.append('Content-Type', 'application/json');
        headers.append(csrfHeader, csrfToken);

        // Show loading state
        const button = document.querySelector(`button[onclick="redeemReward(${rewardId})"]`);
        const originalText = button.innerHTML;
        button.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Processing...';
        button.disabled = true;

        fetch('/loyalty/redeem?rewardId=' + rewardId, {
            method: 'POST',
            headers: headers,
            credentials: 'include'  // Important for session cookies
        })
        .then(response => {
            if(response.ok) {
                return response.json();
            }
            throw new Error('Failed to redeem reward');
        })
        .then(data => {
            alert(data.message || 'Reward redeemed successfully!');
            window.location.reload();
        })
        .catch(error => {
            alert(error.message);
            button.innerHTML = originalText;
            button.disabled = false;
        });
    }
}