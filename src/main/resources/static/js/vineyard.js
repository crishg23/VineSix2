document.addEventListener('DOMContentLoaded', function () {
    let currentVineyardId = null;

    //"Create Vineyard" modal
    const createVineyardButton = document.getElementById('createVineyardButton');
    if (createVineyardButton) {
        createVineyardButton.addEventListener('click', function () {
            $('#createVineyardModal').modal('show');
        });
    }

    // Form submission for creating a new vineyard
    const vineyardForm = document.getElementById('vineyardForm');
    if (vineyardForm) {
        vineyardForm.addEventListener('submit', async function (event) {
            event.preventDefault();

            const formData = new FormData(vineyardForm);

            try {
                const response = await fetch('/myVineyard', {
                    method: 'POST',
                    body: formData,
                });

                if (response.ok) {
                    const newVineyard = await response.json();
                    $('#createVineyardModal').modal('hide');
                    updateVineyardTable(newVineyard);
                    alert('Vineyard created successfully!');
                } else {
                    alert('Error creating vineyard.');
                }
                
            } catch (error) {
                console.error('Error:', error);
                alert('An error occurred while creating the vineyard: ' + error.message);
            }
        });
    }

    // added delete buttons
    document.querySelector('tbody').addEventListener('click', function (event) {
        const target = event.target.closest('.btn-danger');
        if (target) {
            event.preventDefault();
            const vineyardId = target.getAttribute('data-vineyard-id');
            if (vineyardId) {
                showDeleteConfirmation(vineyardId);
            } else {
                console.error('Vineyard ID is missing!');
            }
        }
    });

    // Show delete confirmation modal
    function showDeleteConfirmation(vineyardId) {
        currentVineyardId = vineyardId;
        $('#deleteVineyardModal').modal('show');
    }

    // Handle vineyard deletion
    const confirmDeleteButton = document.getElementById('confirmDeleteButton');
    if (confirmDeleteButton) {
        confirmDeleteButton.addEventListener('click', async function () {
            if (currentVineyardId !== null) {
                try {
                    const response = await fetch('/myVineyard', {
                        method: 'DELETE',
                        headers: {
                            'Content-Type': 'application/json',
                        },
                        body: JSON.stringify({ vineyardId: currentVineyardId }),
                    });

                    if (response.ok) {
                        const row = document.querySelector(`#vineyard-row-${currentVineyardId}`);
                        if (row) row.remove();
                        alert('Vineyard deleted successfully!');
                    } else {
                        alert('Error deleting vineyard.');
                    }
                } catch (error) {
                    console.error('Error:', error);
                    alert('Error deleting vineyard.');
                } finally {
                    $('#deleteVineyardModal').modal('hide');
                }
            }
        });
    }

    // Update the vineyard table dynamically
    function updateVineyardTable(vineyard) {
        const tableBody = document.querySelector('tbody');
        const newRow = document.createElement('tr');
        newRow.setAttribute('id', `vineyard-row-${vineyard.vineyardId}`);

        newRow.innerHTML = `
            <td>${vineyard.vineyardName}</td>
            <td>${vineyard.location}</td>
            <td>${vineyard.totalSize}</td>
            <td>
                <a class="btn btn-danger btn-circle btn-sm" data-vineyard-id="${vineyard.vineyardId}">
                    <i class="fas fa-trash"></i>
                </a>
            </td>
        `;

        tableBody.appendChild(newRow);
    }
});
