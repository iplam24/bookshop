import apiClient from './api';

export default {
  uploadFiles(files) {
    // Dùng FormData để gửi file
    const formData = new FormData();
    for (const file of files) {
      formData.append('files', file);
    }

    return apiClient.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};