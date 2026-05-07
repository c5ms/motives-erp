export default {
  PENDING: { name: 'PENDING', label: '待排产', type: 'warning' },
  SCHEDULED: { name: 'SCHEDULED', label: '已排产', type: 'info' },
  RECEIVING: { name: 'RECEIVING', label: '收料中', type: 'info' },
  RECEIVED: { name: 'RECEIVED', label: '已收料', type: 'primary' },
  IN_PRODUCTION: { name: 'IN_PRODUCTION', label: '生产中', type: 'primary' },
  QUALITY_CHECK: { name: 'QUALITY_CHECK', label: '质检中', type: 'warning' },
  COMPLETED: { name: 'COMPLETED', label: '已完成', type: 'success' },
};