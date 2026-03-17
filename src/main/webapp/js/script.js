// Insert Vehicle
document.getElementById('insertForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const vehicle = {
        name: document.getElementById('insertName').value,
        description: document.getElementById('insertDescription').value,
        date: document.getElementById('insertDate').value,
        status: document.getElementById('insertStatus').value
    };
    
    try {
        const response = await fetch('VehicleServlet', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(vehicle)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            showMessage('Vehicle added successfully! ID: ' + result.id, 'success');
            document.getElementById('insertForm').reset();
            loadVehicles();
        } else {
            showMessage('Error: ' + result.message, 'error');
        }
    } catch (error) {
        showMessage('Error: ' + error.message, 'error');
    }
});

// Update Vehicle
document.getElementById('updateForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const vehicle = {
        id: document.getElementById('updateId').value,
        name: document.getElementById('updateName').value,
        status: document.getElementById('updateStatus').value
    };
    
    try {
        const response = await fetch('VehicleServlet', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(vehicle)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            showMessage('Vehicle updated successfully!', 'success');
            document.getElementById('updateForm').reset();
            loadVehicles();
        } else {
            showMessage('Error: ' + result.message, 'error');
        }
    } catch (error) {
        showMessage('Error: ' + error.message, 'error');
    }
});

// Load All Vehicles
async function loadVehicles() {
    try {
        const response = await fetch('VehicleServlet');
        const vehicles = await response.json();
        
        const vehicleList = document.getElementById('vehicleList');
        
        if (vehicles.length === 0) {
            vehicleList.innerHTML = '<p style="text-align:center; color:#999; margin-top:20px;">No vehicles found</p>';
            return;
        }
        
        let html = '<table class="vehicle-table"><thead><tr>';
        html += '<th>ID</th><th>Name</th><th>Description</th><th>Date</th><th>Status</th>';
        html += '</tr></thead><tbody>';
        
        vehicles.forEach(vehicle => {
            const statusClass = 'status-' + vehicle.status.toLowerCase().replace(' ', '');
            html += `<tr>
                <td>${vehicle.id}</td>
                <td>${vehicle.name}</td>
                <td>${vehicle.description}</td>
                <td>${new Date(vehicle.date).toLocaleDateString()}</td>
                <td><span class="status-badge ${statusClass}">${vehicle.status}</span></td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        vehicleList.innerHTML = html;
    } catch (error) {
        showMessage('Error loading vehicles: ' + error.message, 'error');
    }
}

// Show Message
function showMessage(text, type) {
    const messageDiv = document.getElementById('message');
    messageDiv.textContent = text;
    messageDiv.className = type;
    messageDiv.style.display = 'block';
    
    setTimeout(() => {
        messageDiv.style.display = 'none';
    }, 3000);
}

// Load vehicles on page load
window.onload = loadVehicles;
