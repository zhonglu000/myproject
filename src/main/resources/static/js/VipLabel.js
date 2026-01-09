function checkMembership() {
    fetch('/checkMembership', {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json'
        }
    })
        .then(response => response.json())
        .then(data => {
            const noVipTag = document.getElementById('noVip-tag');
            const vipTag = document.getElementById('vip-tag');
            
            if (!data.isVip) {
                noVipTag.style.display = 'inline-block';
                vipTag.style.display = 'none';
            } else {
                noVipTag.style.display = 'none';
                vipTag.style.display = 'inline-block';
            }
        });
}

checkMembership();
