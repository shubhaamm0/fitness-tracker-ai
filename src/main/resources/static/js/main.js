/**
 * FitPulse AI - Frontend Interactive Scripts
 */

// Mobile Sidebar Toggle
document.addEventListener('DOMContentLoaded', () => {
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');

    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
    }

    // Auto-scroll chat to bottom if chat container exists
    const chatBox = document.getElementById('chatMessages');
    if (chatBox) {
        chatBox.scrollTop = chatBox.scrollHeight;
    }
});

// Quick Activity Tracking from Modal or Form
async function submitActivity(event) {
    event.preventDefault();
    const form = event.target;
    const type = form.type.value;
    const duration = parseInt(form.duration.value);
    const caloriesBurned = parseInt(form.caloriesBurned.value);

    const btn = form.querySelector('button[type="submit"]');
    const originalText = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';

    try {
        const response = await fetch('/api/activities', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                type: type,
                duration: duration,
                caloriesBurned: caloriesBurned,
                startTime: new Date().toISOString()
            })
        });

        if (response.ok) {
            window.location.reload();
        } else {
            const err = await response.json();
            alert('Error logging activity: ' + (err.message || 'Please check your input'));
        }
    } catch (e) {
        alert('Network error while saving activity.');
    } finally {
        btn.disabled = false;
        btn.innerHTML = originalText;
    }
}

// Delete Activity
async function deleteActivity(activityId) {
    if (!confirm('Are you sure you want to delete this activity?')) return;

    try {
        const response = await fetch(`/api/activities/${activityId}`, {
            method: 'DELETE'
        });
        if (response.ok) {
            window.location.reload();
        } else {
            alert('Failed to delete activity.');
        }
    } catch (e) {
        alert('Network error.');
    }
}
